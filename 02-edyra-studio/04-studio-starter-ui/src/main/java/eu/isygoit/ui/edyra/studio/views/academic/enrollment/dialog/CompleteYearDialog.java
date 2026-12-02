package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.BulkTransitionResultDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.edyra.studio.views.common.ServiceErrors;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.util.Collections;
import java.util.List;

/**
 * End of school year: completes every attending enrollment of the chosen year in one go. The server applies the
 * normal rules to each enrollment and leaves the ones that cannot move as they are; the result says how many moved
 * and lists the others with the reason. UI thread only.
 */
public class CompleteYearDialog extends AbstractEditionDialog {

    private final EnrollmentServiceApi service;
    private final ComboBox<SchoolYearMinDto> yearCombo = new ComboBox<>(I18n.t("enrollment.field.school.year"));

    public CompleteYearDialog(EnrollmentServiceApi service, SchoolYearServiceApi schoolYearService,
                              Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.completeYear.title"), onSuccess);
        this.service = service;
        setOkButtonText(I18n.t("enrollment.dialog.completeYear.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        List<SchoolYearMinDto> years;
        try {
            years = schoolYearService.findAllList().getBody();
        } catch (Exception failure) {
            years = null;
        }
        yearCombo.setItems(years == null ? Collections.<SchoolYearMinDto>emptyList() : years);
        yearCombo.setItemLabelGenerator(year -> (year.getName() == null ? "" : year.getName() + " ")
                + "(" + year.getCode() + ")");
        yearCombo.setRequired(true);
        yearCombo.setWidthFull();

        add(StudioDialogLayout.help(I18n.t("enrollment.dialog.completeYear.help")), yearCombo);
    }

    /**
     * {@code "<registration>: <code>"} to "registration: translated blocker".
     */
    private static String skippedText(String detail) {
        int split = detail.lastIndexOf(": ");
        if (split < 0) {
            return detail;
        }
        String code = detail.substring(split + 2);
        String key = "status.blocker." + code;
        String text = I18n.t(key);
        return detail.substring(0, split) + ": " + (key.equals(text) ? code : text);
    }

    @Override
    protected boolean onOk() {
        SchoolYearMinDto year = yearCombo.getValue();
        if (year == null) {
            append(I18n.t("enrollment.dialog.completeYear.error.year"));
            return false;
        }
        try {
            BulkTransitionResultDto result = service.completeYear(year.getCode());
            if (result.getSkipped() == 0) {
                AppNotifications.success(I18n.t("enrollment.dialog.completeYear.done", result.getDone()));
            } else {
                AppNotifications.warning(I18n.t("enrollment.dialog.completeYear.partial",
                        result.getDone(), result.getSkipped()));
                result.getSkippedDetails().forEach(detail -> append(skippedText(detail)));
                return false;
            }
            return true;
        } catch (Exception failure) {
            append(ServiceErrors.detail(failure).orElseGet(() -> I18n.t("enrollment.dialog.completeYear.error")));
            return false;
        }
    }
}
