package eu.isygoit.ui.edyra.studio.views.academic.subject.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.subject.SubjectView;

/**
 * Update dialog for {@link SubjectDto}. The form itself lives in
 * {@link AbstractSubjectFormDialog}; this class only updates the subject.
 *
 * <p>The {@code category} picker is fed from the {@code SUBCAT} annex table;
 * a brand-new category typed by the user is created automatically.
 */
public class UpdateSubjectDialog extends AbstractSubjectFormDialog {

    private final SubjectDto original;

    public UpdateSubjectDialog(SubjectView parentView,
                               SubjectServiceApi service,
                               AnnexServiceApi annexService,
                               SubjectDto original,
                               Runnable onSuccess) {
        super(I18n.t("subject.dialog.update.title", original.getName()), onSuccess,
                "subject.dialog.update", parentView, service, annexService);
        this.original = original;
        setOkButtonText(I18n.t("subject.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    SubjectDto target() {
        return original;
    }

    @Override
    boolean persist(SubjectDto dto) {
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("subject.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}