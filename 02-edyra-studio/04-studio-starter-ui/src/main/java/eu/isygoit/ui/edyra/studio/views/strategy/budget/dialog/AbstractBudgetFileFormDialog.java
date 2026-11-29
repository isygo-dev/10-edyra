package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.dto.common.LinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Save flow shared by the budget, budget line and budget allocation form
 * dialogs: validate, copy the form into the DTO, persist it, then upload the
 * staged attachments and report the outcome.
 *
 * <p>{@code D} is the edited DTO, {@code F} the type of its attachments.
 * Message keys follow {@code <prefix>.success}, {@code <prefix>.success.with.files},
 * {@code <prefix>.success.but.upload.failed} and {@code <prefix>.error}, where
 * the prefix is e.g. {@code budget.dialog.create}.
 *
 * <p>Attachments are managed by {@link #stagedFiles()}, whose category column
 * is an annex-backed picker fed from {@value #BUDGET_FILE_CATEGORY_TABLE}
 * (see {@link #fileCategoryEditor()}): existing values can be picked, new
 * ones are inserted into the annex with the current UI language. All three
 * budget entities share the same table; rows fall back to a plain text field
 * when the annex service is unreachable.
 */
@Slf4j
abstract class AbstractBudgetFileFormDialog<D, F extends LinkedFileDto<Long>> extends AbstractEditionDialog {

    /**
     * Annex table that stores the budget file categories (budget, budget line
     * and budget allocation attachments all share the same table).
     */
    private static final String BUDGET_FILE_CATEGORY_TABLE = "BUDFILECAT";

    private final String messagePrefix;
    private final boolean creating;

    /**
     * Staged attachments; created by the subclass form.
     */
    AdditionalFilesManager<F> additionalFilesManager;

    AbstractBudgetFileFormDialog(String title, Runnable onSuccess, String messagePrefix, boolean creating) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Attachments manager preconfigured for staged uploads (not built yet).
     *
     * <p>The category cell of every row is an annex-backed picker fed from
     * {@value #BUDGET_FILE_CATEGORY_TABLE}: existing values can be picked, a
     * value not already present is inserted into the annex with the current
     * UI language (see {@link AnnexPickers}).
     */
    static <T extends LinkedFileDto<Long>> AdditionalFilesManager<T> stagedFiles() {
        return AdditionalFilesManager.<T>empty()
                .dropLabel(I18n.t("budget.upload.drop.label"))
                .staging(true)
                .maxFileSize(StudioUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(StudioUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor());
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value #BUDGET_FILE_CATEGORY_TABLE}.
     * Free text is allowed: a value not already in the annex is inserted with
     * the current UI language (see {@link AnnexPickers}).
     *
     * <p>Returns {@code null} when the annex service cannot be resolved, so
     * callers keep the default text-field behaviour.
     */
    static BiFunction<String, Consumer<String>, Component> fileCategoryEditor() {
        AnnexServiceApi svc;
        try {
            svc = SpringContextUtil.getBean(AnnexServiceApi.class);
        } catch (Exception e) {
            log.warn("AnnexServiceApi unavailable; budget file categories will stay free-text", e);
            return null;
        }
        if (svc == null) {
            return null;
        }
        return (currentValue, onChange) -> {
            ComboBox<String> picker = AnnexPickers.pickerWithoutLabel(
                    "files.category.placeholder",
                    BUDGET_FILE_CATEGORY_TABLE,
                    svc,
                    AnnexPickers.currentLanguage());
            picker.addThemeVariants(ComboBoxVariant.LUMO_SMALL);
            picker.setAriaLabel(I18n.t("files.category.placeholder"));
            picker.setWidthFull();
            // Seed the value before the listener so the initial set does not fire
            // onChange (which, for a committed file, would hit the backend).
            AnnexPickers.select(picker, currentValue);
            picker.addValueChangeListener(e -> onChange.accept(e.getValue()));
            return picker;
        };
    }

    /**
     * Vaadin 24 refuses {@code null} on String-based fields: normalise to "".
     */
    static String safe(String value) {
        return value != null ? value : "";
    }

    /**
     * Whole-number field for a reference id.
     */
    static NumberField idField(String labelKey) {
        NumberField field = new NumberField(I18n.t(labelKey));
        field.setMin(0);
        field.setStep(1);
        return field;
    }

    /**
     * Amount field (non negative, step 100).
     */
    static NumberField amountField(String labelKey) {
        NumberField field = new NumberField(I18n.t(labelKey));
        field.setMin(0.0);
        field.setStep(100.0);
        return field;
    }

    static void setNumber(NumberField field, Number value) {
        if (value != null) {
            field.setValue(value.doubleValue());
        }
    }

    static Long asLong(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.longValue();
    }

    /* ══════════════════════════════════════════════════════════════
     * Shared form parts
     * ══════════════════════════════════════════════════════════════ */

    static Integer asInteger(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.intValue();
    }

    static BigDecimal asBigDecimal(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : BigDecimal.valueOf(v);
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Appends an error message and returns false when the form is invalid.
     */
    abstract boolean isValid();

    /**
     * The DTO that receives the form values on save.
     */
    abstract D target();

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    abstract void applyTo(D dto);

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Persists the DTO; returns the stored id, or null after appending an error.
     */
    abstract Long persist(D dto);

    /**
     * Uploads one staged attachment of the stored entity.
     */
    abstract ResponseEntity<List<F>> upload(Long id, MultipartFile file);

    /**
     * Stores the category of an attachment of the stored entity.
     */
    abstract ResponseEntity<Boolean> updateCategory(Long id, Long fileId, String category);

    /**
     * Shows or hides the parent view loading indicator (no-op by default).
     */
    void loading(boolean show) {
    }

    /**
     * Titled section holding the attachments manager.
     */
    final Component filesSection(String titleKey) {
        VerticalLayout section = StudioDialogLayout.section(I18n.t(titleKey), VaadinIcon.FILE);
        section.add(additionalFilesManager);
        return section;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        loading(true);
        try {
            D dto = target();
            applyTo(dto);

            Long id = persist(dto);
            if (id == null) {
                return false;
            }

            boolean hadPending = additionalFilesManager.hasPendingFiles();
            int[] outcome = uploadPending(id);
            append(successMessage(outcome[0], outcome[1], hadPending));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            loading(false);
        }
    }

    /**
     * Uploads the staged attachments; returns {uploaded, failed}.
     */
    private int[] uploadPending(Long id) {
        int uploaded = 0;
        int failed = 0;
        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<F>> response = upload(id, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> updateCategory(id, fid, cat));
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    if (!creating) {
                        for (F file : response.getBody()) {
                            additionalFilesManager.addFile(file);
                        }
                    }
                    uploaded += response.getBody().size();
                } else {
                    failed++;
                    append(I18n.t("budget.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failed++;
                log.error("Failed to upload {}", pending.name, ex);
                append(I18n.t("budget.upload.error", ex.getMessage()));
            }
        }
        additionalFilesManager.clearPendingFiles();
        return new int[]{uploaded, failed};
    }

    private String successMessage(int uploaded, int failed, boolean hadPending) {
        if (creating && !hadPending) {
            return I18n.t(messagePrefix + ".success");
        }
        if (failed > 0) {
            return I18n.t(messagePrefix + ".success.but.upload.failed", failed);
        }
        if (creating || uploaded > 0) {
            return I18n.t(messagePrefix + ".success.with.files", uploaded);
        }
        return I18n.t(messagePrefix + ".success");
    }
}