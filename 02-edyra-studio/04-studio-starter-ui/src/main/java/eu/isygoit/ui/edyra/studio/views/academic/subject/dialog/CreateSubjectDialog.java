package eu.isygoit.ui.edyra.studio.views.academic.subject.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.subject.SubjectView;

/**
 * Create dialog for {@link SubjectDto}. The form itself lives in
 * {@link AbstractSubjectFormDialog}; this class only creates the subject.
 *
 * <p>Level rows are pre-seeded by the form; no level data is submitted
 * until the user fills in {@code weeklyHours} / {@code coefficient}.
 *
 * <p>The {@code category} picker is fed from the {@code SUBCAT} annex table;
 * a brand-new category typed by the user is created automatically.
 */
public class CreateSubjectDialog extends AbstractSubjectFormDialog {

    private SubjectDto createdSubject;

    public CreateSubjectDialog(SubjectView parentView,
                               SubjectServiceApi service,
                               AnnexServiceApi annexService,
                               Runnable onSuccess) {
        super(I18n.t("subject.dialog.create.title"), onSuccess, "subject.dialog.create",
                parentView, service, annexService);
        setOkButtonText(I18n.t("subject.dialog.create.button"));

        buildForm();
        statusCombo.setValue(IEnumSubjectStatus.Types.ACTIVE);
    }

    @Override
    SubjectDto target() {
        return createdSubject == null ? new SubjectDto() : createdSubject;
    }

    @Override
    boolean persist(SubjectDto dto) {
        var response = dto.getId() == null ? service.create(dto) : service.update(dto.getId(), dto);
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null || response.getBody().getId() == null) {
            append(I18n.t("subject.dialog.create.error",
                    response == null ? "no response" : "HTTP " + response.getStatusCode().value()));
            return false;
        }
        dto.setId(response.getBody().getId());
        dto.setCode(response.getBody().getCode());
        createdSubject = dto;
        return true;
    }
}