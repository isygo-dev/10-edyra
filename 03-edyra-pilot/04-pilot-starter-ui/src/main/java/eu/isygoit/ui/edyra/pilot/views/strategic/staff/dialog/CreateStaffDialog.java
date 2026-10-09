package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.enums.IEnumContractType;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.enums.IEnumWorkload;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Create dialog for {@link StaffDto}. The form itself lives in
 * {@link AbstractStaffFormDialog}; this class only creates the staff member.
 */
public class CreateStaffDialog extends AbstractStaffFormDialog {

    private static final int DEFAULT_LEAVE_DAYS = 15;
    private static final double DEFAULT_WEEKLY_HOURS = 18.0;
    private static final double DEFAULT_FTE = 1.0;

    private final Consumer<StaffDto> onStaffCreated;
    private StaffDto created;

    public CreateStaffDialog(StaffView parentView,
                             StaffFacadeServiceApi service,
                             SchoolLevelServiceApi levelService,
                             SubjectServiceApi subjectService,
                             Runnable onSuccess) {
        this(service, levelService, subjectService, onSuccess, null,
                parentView == null ? null : parentView::showLoading);
    }

    public CreateStaffDialog(StaffFacadeServiceApi service,
                             SchoolLevelServiceApi levelService,
                             SubjectServiceApi subjectService,
                             Consumer<StaffDto> onStaffCreated,
                             Consumer<Boolean> loadingHandler) {
        this(service, levelService, subjectService, null, onStaffCreated, loadingHandler);
    }

    private CreateStaffDialog(StaffFacadeServiceApi service,
                              SchoolLevelServiceApi levelService,
                              SubjectServiceApi subjectService,
                              Runnable onSuccess,
                              Consumer<StaffDto> onStaffCreated,
                              Consumer<Boolean> loadingHandler) {
        super(I18n.t("staff.dialog.create.title"), onSuccess, "staff.dialog.create",
                loadingHandler, service, levelService, subjectService);
        this.onStaffCreated = onStaffCreated;
        setOkButtonText(I18n.t("staff.dialog.create.button"));

        buildForm();
        statusCombo.setValue(IEnumStaffStatus.Types.ACTIVE);
        hireDatePicker.setValue(LocalDate.now());
        contractCombo.setValue(IEnumContractType.Types.PERMANENT);
        workloadCombo.setValue(IEnumWorkload.Types.FULL_TIME);
        weeklyHoursField.setValue(DEFAULT_WEEKLY_HOURS);
        fteField.setValue(DEFAULT_FTE);
        remainingLeaveField.setValue((double) DEFAULT_LEAVE_DAYS);
    }

    @Override
    String photoButtonKey() {
        return "staff.field.upload.image";
    }

    @Override
    String singleFileDropKey() {
        return "staff.upload.drop.single";
    }

    @Override
    int emptyLeaveDays() {
        return DEFAULT_LEAVE_DAYS;
    }

    @Override
    StaffDto target() {
        return new StaffDto();
    }

    @Override
    Long persist(StaffDto dto) {
        ResponseEntity<StaffDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("staff.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        created = response.getBody();
        return created.getId();
    }

    @Override
    void afterSaved(StaffDto saved) {
        if (onStaffCreated != null && created != null) {
            onStaffCreated.accept(created);
        }
    }
}
