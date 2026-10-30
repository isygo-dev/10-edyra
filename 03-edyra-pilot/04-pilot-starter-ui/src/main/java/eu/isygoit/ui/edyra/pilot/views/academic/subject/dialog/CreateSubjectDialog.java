package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.IEnumSubjectCategory;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectView;

/**
 * Create dialog for {@link SubjectDto}. The form itself lives in
 * {@link AbstractSubjectFormDialog}; this class only creates the subject.
 *
 * <p>Level rows are pre-seeded by the form; no level data is submitted
 * until the user fills in {@code weeklyHours} / {@code coefficient}.
 */
public class CreateSubjectDialog extends AbstractSubjectFormDialog {

    public CreateSubjectDialog(SubjectView parentView,
                               SubjectServiceApi service,
                               Runnable onSuccess) {
        super(I18n.t("subject.dialog.create.title"), onSuccess, "subject.dialog.create", parentView, service);
        setOkButtonText(I18n.t("subject.dialog.create.button"));

        buildForm();
        categoryCombo.setValue(IEnumSubjectCategory.Types.values()[0]);
        statusCombo.setValue(IEnumSubjectStatus.Types.ACTIVE);
    }

    @Override
    SubjectDto target() {
        return new SubjectDto();
    }

    @Override
    boolean persist(SubjectDto dto) {
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("subject.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}