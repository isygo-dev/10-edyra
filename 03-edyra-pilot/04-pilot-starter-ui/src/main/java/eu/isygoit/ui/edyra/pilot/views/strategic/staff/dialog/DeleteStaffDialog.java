package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.StaffService;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;
import lombok.extern.slf4j.Slf4j;

/**
 * Dialog for deleting a staff member with PIN confirmation.
 * Extends PinBaseActionDialog to require a confirmation code.
 */
@Slf4j
public class DeleteStaffDialog extends PinBaseActionDialog {

    private final StaffView parentView;
    private final StaffService service;
    private final StaffDto staff;

    public DeleteStaffDialog(StaffView parentView,
                             StaffService service,
                             StaffDto staff,
                             Runnable onSuccess) {
        super(I18n.t("staff.dialog.delete.title"),
                I18n.t("staff.dialog.delete.confirmation", staff.getFirstName() + " " + staff.getLastName()),
                onSuccess, true);
        this.parentView = parentView;
        this.service = service;
        this.staff = staff;

        setOkButtonText(I18n.t("staff.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("staff.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.deleteById(staff.getId());
            append(I18n.t("staff.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting staff member {}", staff.getId(), e);
            append(I18n.t("staff.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}