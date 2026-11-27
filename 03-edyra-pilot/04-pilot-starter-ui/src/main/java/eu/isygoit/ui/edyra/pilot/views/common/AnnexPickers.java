package eu.isygoit.ui.edyra.pilot.views.common;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Builds a {@link ComboBox} fed from an annex table and persisted through
 * {@link AnnexServiceApi}. The picker displays the {@code translated} value
 * (per the annex fallback in {@code AnnexModel#getTranslated()}), filters
 * rows on the current UI language, and — when the user types a value that
 * is not yet present — creates a new annex row, <b>only after the user has
 * pressed Enter and confirmed in a dialog</b>. Leaving the field (blur) or
 * cancelling the dialog never creates anything: the typed text is reverted to
 * the previous value. The new row has:
 * <ul>
 *   <li>{@code tableCode} = the table code passed to {@link #picker},</li>
 *   <li>{@code language}  = the current UI language,</li>
 *   <li>{@code value}     = the user-entered string,</li>
 *   <li>{@code translated}= the same string (so the display is stable).</li>
 * </ul>
 *
 * <p>{@link #select(ComboBox, String)} is used by the form when populating an
 * existing entity: a stored value that is not in the current picker list
 * (e.g. a legacy free-text value, or a translation recorded under another
 * language) is appended so it stays visible and round-trips on save.
 */
@Slf4j
public final class AnnexPickers {

    /**
     * Max delay between the Enter key and the custom-value event it triggers.
     */
    private static final long ENTER_WINDOW_MS = 1000;

    private AnnexPickers() {
    }

    /**
     * Builds the picker. Reuses an empty item list when the annex lookup
     * fails, so the caller's form never blocks on a transient error — the
     * user can still type a value.
     */
    public static ComboBox<String> picker(String labelKey,
                                          String tableCode,
                                          AnnexServiceApi annexService,
                                          IEnumLanguage.Types language) {
        ComboBox<String> picker = new ComboBox<>(I18n.t(labelKey));
        configurePicker(picker, tableCode, annexService, language);
        return picker;
    }

    /**
     * Same as {@link #picker(String, String, AnnexServiceApi, IEnumLanguage.Types)}
     * but with a <b>placeholder</b> and no label, so the picker can be
     * embedded inside a compact row (e.g. a linked-file row) without
     * changing the layout.
     */
    public static ComboBox<String> pickerWithoutLabel(String placeholderKey,
                                                      String tableCode,
                                                      AnnexServiceApi annexService,
                                                      IEnumLanguage.Types language) {
        ComboBox<String> picker = new ComboBox<>();
        picker.setPlaceholder(I18n.t(placeholderKey));
        configurePicker(picker, tableCode, annexService, language);
        return picker;
    }

    private static void configurePicker(ComboBox<String> picker,
                                        String tableCode,
                                        AnnexServiceApi annexService,
                                        IEnumLanguage.Types language) {
        picker.setItems(loadValues(annexService, tableCode, language));
        picker.setAllowCustomValue(true);
        picker.setClearButtonVisible(true);

        // The web component fires "custom-value-set" on Enter *and* on blur: remember Enter presses so only
        // those can lead to a new annex entry.
        AtomicLong enterAt = new AtomicLong(0);
        picker.getElement()
                .addEventListener("keydown", e -> enterAt.set(System.currentTimeMillis()))
                .setFilter("event.key === 'Enter'");

        picker.addCustomValueSetListener(event -> {
            String raw = event.getDetail();
            if (raw == null || raw.isBlank()) return;
            String value = raw.trim();
            String previous = picker.getValue();

            UI ui = UI.getCurrent();
            if (ui == null) return;
            // Deferred to the end of the round-trip so the Enter key event has been handled, whatever its order.
            ui.beforeClientResponse(picker, ctx -> {
                boolean viaEnter = System.currentTimeMillis() - enterAt.getAndSet(0) < ENTER_WINDOW_MS;
                if (!viaEnter) {
                    restoreInput(picker, previous);
                    return;
                }

                List<String> current = picker.getListDataView().getItems().toList();
                String existing = current.stream()
                        .filter(v -> v.equalsIgnoreCase(value))
                        .findFirst()
                        .orElse(null);
                if (existing != null) {
                    picker.setValue(existing);
                    return;
                }
                confirmAndAdd(picker, current, value, previous, tableCode, annexService, language);
            });
        });
    }

    /**
     * Asks the user to confirm before the new value is added to the picker and inserted into the annex.
     * Cancelling (or closing the dialog) puts the previous value back.
     */
    private static void confirmAndAdd(ComboBox<String> picker,
                                      List<String> current,
                                      String value,
                                      String previous,
                                      String tableCode,
                                      AnnexServiceApi annexService,
                                      IEnumLanguage.Types language) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader(I18n.t("annex.picker.add.title"));
        dialog.setText(I18n.t("annex.picker.add.message", value));
        dialog.setConfirmText(I18n.t("annex.picker.add.confirm"));
        dialog.setCancelable(true);
        dialog.setCancelText(I18n.t("annex.picker.add.cancel"));

        dialog.addConfirmListener(e -> {
            List<String> extended = new ArrayList<>(current);
            extended.add(value);
            picker.setItems(extended);
            picker.setValue(value);
            persist(annexService, tableCode, value, language);
        });
        dialog.addCancelListener(e -> restoreInput(picker, previous));
        dialog.open();
    }

    /**
     * Puts the previously selected value (or nothing) back in the input, discarding the typed text.
     */
    private static void restoreInput(ComboBox<String> picker, String previous) {
        picker.getElement().executeJs("this._inputElementValue = $0", previous == null ? "" : previous);
    }

    /**
     * Selects a stored value on the picker; appends it to the items when it
     * is not already present. {@code null}/blank clears the picker.
     */
    public static void select(ComboBox<String> picker, String value) {
        if (picker == null) return;
        if (value == null || value.isBlank()) {
            picker.setValue(null);
            return;
        }
        List<String> current = new ArrayList<>(picker.getListDataView().getItems().toList());
        if (!current.contains(value)) {
            current.add(value);
            picker.setItems(current);
        }
        picker.setValue(value);
    }

    /**
     * Maps the current Vaadin UI locale to the corresponding annex language.
     * Falls back to {@link IEnumLanguage.Types#FR} when no locale is set.
     */
    public static IEnumLanguage.Types currentLanguage() {
        try {
            Locale locale = UI.getCurrent() != null ? UI.getCurrent().getLocale() : null;
            if (locale != null && locale.getLanguage() != null) {
                return switch (locale.getLanguage()) {
                    case "en" -> IEnumLanguage.Types.EN;
                    case "ar" -> IEnumLanguage.Types.AR;
                    case "it" -> IEnumLanguage.Types.IT;
                    case "es", "sp" -> IEnumLanguage.Types.SP;
                    case "de" -> IEnumLanguage.Types.DE;
                    default -> IEnumLanguage.Types.FR;
                };
            }
        } catch (Exception ignored) {
            // fall through to FR
        }
        return IEnumLanguage.Types.FR;
    }

    private static List<String> loadValues(AnnexServiceApi annexService,
                                           String tableCode,
                                           IEnumLanguage.Types language) {
        if (annexService == null) return new ArrayList<>();
        try {
            var response = annexService.getAnnexByTableCode(tableCode);
            if (response == null
                    || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                return new ArrayList<>();
            }
            return response.getBody().stream()
                    .filter(a -> a.getLanguage() == null || a.getLanguage() == language)
                    .filter(a -> {
                        String v = a.getTranslated();
                        return v != null && !v.isBlank();
                    })
                    .sorted(Comparator
                            .comparing(AnnexDto::getAnnexOrder,
                                    Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(AnnexDto::getTranslated))
                    .map(AnnexDto::getTranslated)
                    .distinct()
                    .toList();
        } catch (Exception e) {
            log.warn("Failed to load annex '{}' values for picker", tableCode, e);
            return new ArrayList<>();
        }
    }

    private static void persist(AnnexServiceApi annexService,
                                String tableCode,
                                String value,
                                IEnumLanguage.Types language) {
        if (annexService == null) return;
        try {
            AnnexDto dto = AnnexDto.builder()
                    .tableCode(tableCode)
                    .language(language)
                    .value(value)
                    .translated(value)
                    .build();
            annexService.create(dto);
        } catch (Exception e) {
            log.warn("Failed to persist new annex entry for '{}': {}", tableCode, value, e);
        }
    }
}