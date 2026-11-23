package eu.isygoit.ui.edyra.pilot.views.strategy.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import eu.isygoit.dto.common.LinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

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
 */
@Slf4j
abstract class AbstractBudgetFileFormDialog<D, F extends LinkedFileDto<Long>> extends AbstractEditionDialog {

    private final String messagePrefix;
    private final boolean creating;

    /**
     * Staged attachments; created by the subclass form.
     */
    AdditionalFilesManager<F> filesManager;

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
     */
    static <T extends LinkedFileDto<Long>> AdditionalFilesManager<T> stagedFiles() {
        return AdditionalFilesManager.<T>empty()
                .dropLabel(I18n.t("budget.upload.drop.label"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES);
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
        VerticalLayout section = PilotDialogLayout.section(I18n.t(titleKey), VaadinIcon.FILE);
        section.add(filesManager);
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

            boolean hadPending = filesManager.hasPendingFiles();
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
        for (PendingFile pending : filesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<F>> response = upload(id, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> updateCategory(id, fid, cat));
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    if (!creating) {
                        for (F file : response.getBody()) {
                            filesManager.addFile(file);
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
        filesManager.clearPendingFiles();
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
