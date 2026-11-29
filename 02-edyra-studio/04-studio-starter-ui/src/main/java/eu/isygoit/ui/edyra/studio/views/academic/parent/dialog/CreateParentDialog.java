package eu.isygoit.ui.edyra.studio.views.academic.parent.dialog;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.parent.ParentView;
import org.springframework.http.ResponseEntity;

import java.util.function.Consumer;

public class CreateParentDialog extends AbstractParentFormDialog {

    private final Consumer<ParentDto> onCreated; // nullable
    private ParentDto created;

    public CreateParentDialog(ParentView parentView,
                              ParentFacadeServiceApi service,
                              Runnable onSuccess) {
        this(parentView, service, onSuccess, null);
    }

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
        ResponseEntity<ParentDto> response;
        try {
            response = service.create(dto);
        } catch (Exception e) {
            append(I18n.t("parent.dialog.create.error", "—"));
            return null;
        }

        if (response == null
                || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            String reason = response == null ? "no response" : "HTTP " + response.getStatusCode();
            append(I18n.t("parent.dialog.create.error", reason));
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

    @Override
    void afterSave() {
        if (onCreated != null && created != null) {
            onCreated.accept(created);
        }
    }
}