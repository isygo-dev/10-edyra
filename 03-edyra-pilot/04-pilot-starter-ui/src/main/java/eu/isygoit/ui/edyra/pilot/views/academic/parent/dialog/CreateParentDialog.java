package eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.parent.ParentView;
import org.springframework.http.ResponseEntity;

import java.util.function.Consumer;

/**
 * Create dialog for {@link ParentDto}. The form itself lives in
 * {@link AbstractParentFormDialog}; this class only creates the parent.
 *
 * <p>Two entry points:
 * <ul>
 *   <li>from {@link ParentView} — {@code parentView} is non-null; loading is
 *       driven by the view.</li>
 *   <li>from inside another dialog (e.g. the student parents editor) —
 *       {@code parentView == null}, and the caller supplies an
 *       {@code onCreated} consumer to receive the freshly-created
 *       {@link ParentDto}.</li>
 * </ul>
 */
public class CreateParentDialog extends AbstractParentFormDialog {

    private final Consumer<ParentDto> onCreated; // nullable
    private ParentDto created;

    /**
     * Legacy entry point — from {@link ParentView}.
     */
    public CreateParentDialog(ParentView parentView,
                              ParentFacadeServiceApi service,
                              Runnable onSuccess) {
        this(parentView, service, onSuccess, null);
    }

    /**
     * Rich entry point — the {@code onCreated} consumer receives the freshly
     * created {@link ParentDto} after a successful save (and after staged
     * files have been flushed).
     */
    public CreateParentDialog(ParentView parentView,
                              ParentFacadeServiceApi service,
                              Runnable onSuccess,
                              Consumer<ParentDto> onCreated) {
        super(I18n.t("parent.dialog.create.title"), onSuccess, "parent.dialog.create",
                parentView, service);
        this.onCreated = onCreated;
        setOkButtonText(I18n.t("parent.dialog.create.button"));

        buildForm();
        activeCheckbox.setValue(true);
    }

    @Override
    String photoButtonKey() {
        return "parent.field.upload.image";
    }

    @Override
    String singleFileDropKey() {
        return "parent.upload.drop.single";
    }

    @Override
    ParentDto target() {
        return new ParentDto();
    }

    @Override
    Long persist(ParentDto dto) {
        ResponseEntity<ParentDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("parent.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        created = response.getBody();
        return created.getId();
    }

    @Override
    void onImageUploaded(ParentDto stored) {
        if (created != null) {
            created.setImagePath(stored.getImagePath());
        }
    }

    @Override
    void onFileUploaded(ParentDto stored) {
        if (created != null) {
            created.setOriginalFileName(stored.getOriginalFileName());
        }
    }

    /** Notifies the caller — used by the student parents editor. */
    @Override
    void afterSave() {
        if (onCreated != null && created != null) {
            onCreated.accept(created);
        }
    }
}
