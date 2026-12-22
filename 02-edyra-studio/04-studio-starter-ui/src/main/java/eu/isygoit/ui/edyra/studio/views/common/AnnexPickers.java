package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.Span;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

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
 * <p>{@link #multiPicker} is the multi-selection variant ({@link MultiSelectComboBox}) with the same
 * Enter + confirmation rule; {@link #selectAll} populates it from stored values.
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
     * Generic labelled picker for {@code tableCode}: resolves {@link AnnexServiceApi} from the Spring context and
     * uses the current UI language, so callers only pass keys and the table code. {@code placeholderKey} may be
     * {@code null}. If the service cannot be resolved the picker starts empty and nothing is persisted.
     */
    public static ComboBox<String> picker(String labelKey, String placeholderKey, String tableCode) {
        ComboBox<String> picker = picker(labelKey, tableCode, annexService(), currentLanguage());
        if (placeholderKey != null) {
            picker.setPlaceholder(I18n.t(placeholderKey));
        }
        return picker;
    }

    /**
     * Multi-selection counterpart of {@link #picker(String, String, String)}.
     */
    public static MultiSelectComboBox<String> multiPicker(String labelKey, String placeholderKey, String tableCode) {
        return multiPicker(labelKey, placeholderKey, tableCode, annexService(), currentLanguage());
    }

    private static AnnexServiceApi annexService() {
        try {
            return SpringContextUtil.getBean(AnnexServiceApi.class);
        } catch (Exception e) {
            log.warn("AnnexServiceApi unavailable; annex pickers will start empty", e);
            return null;
        }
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

        AtomicLong enterAt = trackEnter(picker);
        picker.addCustomValueSetListener(event -> {
            String previous = picker.getValue();
            onCustomValue(picker, enterAt, event.getDetail(),
                    () -> picker.getListDataView().getItems().toList(),
                    existing -> picker.setValue(existing),
                    (items, value) -> {
                        picker.setItems(items);
                        picker.setValue(value);
                    },
                    () -> restoreInput(picker, previous),
                    tableCode, annexService, language);
        });
    }

    /**
     * Multi-selection picker fed from an annex table. A value that is not yet in the annex is added only after
     * the user pressed Enter and confirmed (same rule as {@link #picker}); it is then selected along with the
     * values already chosen. {@code annexService} may be {@code null}: the list is then empty and nothing is
     * persisted. {@code placeholderKey} may be {@code null}.
     */
    public static MultiSelectComboBox<String> multiPicker(String labelKey,
                                                          String placeholderKey,
                                                          String tableCode,
                                                          AnnexServiceApi annexService,
                                                          IEnumLanguage.Types language) {
        MultiSelectComboBox<String> picker = new MultiSelectComboBox<>(I18n.t(labelKey));
        if (placeholderKey != null) {
            picker.setPlaceholder(I18n.t(placeholderKey));
        }
        picker.setItems(loadValues(annexService, tableCode, language));
        picker.setAllowCustomValue(true);
        picker.setClearButtonVisible(true);

        AtomicLong enterAt = trackEnter(picker);
        picker.addCustomValueSetListener(event -> onCustomValue(picker, enterAt, event.getDetail(),
                () -> picker.getListDataView().getItems().toList(),
                existing -> {
                    Set<String> selection = new LinkedHashSet<>(picker.getValue());
                    selection.add(existing);
                    picker.setValue(selection);
                    restoreInput(picker, "");
                },
                (items, value) -> {
                    Set<String> selection = new LinkedHashSet<>(picker.getValue());
                    picker.setItems(items);
                    selection.add(value);
                    picker.setValue(selection);
                    restoreInput(picker, "");
                },
                () -> restoreInput(picker, ""),
                tableCode, annexService, language));
        return picker;
    }

    /**
     * Remembers Enter presses: the web component fires "custom-value-set" on Enter <em>and</em> on blur, and only
     * Enter may lead to a new annex entry.
     */
    private static AtomicLong trackEnter(Component picker) {
        AtomicLong enterAt = new AtomicLong(0);
        picker.getElement()
                .addEventListener("keydown", e -> enterAt.set(System.currentTimeMillis()))
                .setFilter("event.key === 'Enter'");
        return enterAt;
    }

    /**
     * Shared custom-value handling of the single and multi pickers: blur reverts the typed text, Enter on a value
     * already present (ignoring case) selects it, Enter on a new value asks for confirmation.
     */
    private static void onCustomValue(Component picker,
                                      AtomicLong enterAt,
                                      String raw,
                                      Supplier<List<String>> currentItems,
                                      Consumer<String> selectExisting,
                                      BiConsumer<List<String>, String> addAndSelect,
                                      Runnable restore,
                                      String tableCode,
                                      AnnexServiceApi annexService,
                                      IEnumLanguage.Types language) {
        if (raw == null || raw.isBlank()) return;
        String value = raw.trim();

        UI ui = UI.getCurrent();
        if (ui == null) return;
        // Deferred to the end of the round-trip so the Enter key event has been handled, whatever its order.
        ui.beforeClientResponse(picker, ctx -> {
            boolean viaEnter = System.currentTimeMillis() - enterAt.getAndSet(0) < ENTER_WINDOW_MS;
            if (!viaEnter) {
                restore.run();
                return;
            }

            List<String> current = currentItems.get();
            String existing = current.stream()
                    .filter(v -> v.equalsIgnoreCase(value))
                    .findFirst()
                    .orElse(null);
            if (existing != null) {
                selectExisting.accept(existing);
                return;
            }
            confirmAndAdd(current, value, addAndSelect, restore, tableCode, annexService, language);
        });
    }

    /**
     * Asks the user to confirm before the new value is added to the picker and inserted into the annex.
     * Cancelling (or closing the dialog) restores the input.
     */
    private static void confirmAndAdd(List<String> current,
                                      String value,
                                      BiConsumer<List<String>, String> addAndSelect,
                                      Runnable restore,
                                      String tableCode,
                                      AnnexServiceApi annexService,
                                      IEnumLanguage.Types language) {
        boolean[] confirmed = {false};
        BaseActionDialog dialog = new BaseActionDialog(I18n.t("annex.picker.add.title")) {
            {
                setOkButtonText(I18n.t("annex.picker.add.confirm"));
                setCancelButtonText(I18n.t("annex.picker.add.cancel"));
                addContent(new Span(I18n.t("annex.picker.add.message", value)));
            }

            @Override
            protected boolean onOk() {
                confirmed[0] = true;
                List<String> extended = new ArrayList<>(current);
                extended.add(value);
                addAndSelect.accept(extended, value);
                persist(annexService, tableCode, value, language);
                return true;
            }
        };
        // Cancel, Esc and outside click all discard what the user typed.
        dialog.addOpenedChangeListener(e -> {
            if (!e.isOpened() && !confirmed[0]) {
                restore.run();
            }
        });
        dialog.open();
    }

    /**
     * Puts the given text (or nothing) back in the input, discarding what the user typed.
     */
    private static void restoreInput(Component picker, String text) {
        picker.getElement().executeJs("this._inputElementValue = $0", text == null ? "" : text);
    }

    /**
     * Selects stored values on a multi picker; values missing from the items are appended so they stay visible
     * and round-trip on save. {@code null}/empty clears the picker.
     */
    public static void selectAll(MultiSelectComboBox<String> picker, Collection<String> values) {
        if (picker == null) return;
        if (values == null || values.isEmpty()) {
            picker.clear();
            return;
        }
        List<String> current = new ArrayList<>(picker.getListDataView().getItems().toList());
        boolean added = false;
        for (String v : values) {
            if (!current.contains(v)) {
                current.add(v);
                added = true;
            }
        }
        if (added) {
            picker.setItems(current);
        }
        picker.setValue(new LinkedHashSet<>(values));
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