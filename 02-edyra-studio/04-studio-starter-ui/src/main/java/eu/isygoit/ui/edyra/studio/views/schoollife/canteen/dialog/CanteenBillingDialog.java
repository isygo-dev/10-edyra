package eu.isygoit.ui.edyra.studio.views.schoollife.canteen.dialog;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.CanteenBillingEntryServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.CanteenBillingEntryDto;
import eu.isygoit.dto.data.CanteenBillingEntryMinDto;
import eu.isygoit.enums.IEnumCanteenBillingEntryType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioMoney;
import eu.isygoit.ui.edyra.studio.views.schoollife.dialog.SchoolLifeRecordDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.dialog.SchoolLifeRecordFormDialog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class CanteenBillingDialog {

    private final CanteenBillingEntryServiceApi service;
    private final StudentServiceApi studentService;
    private final Runnable onChange;
    private final Consumer<Boolean> loading;

    public CanteenBillingDialog(CanteenBillingEntryServiceApi service, StudentServiceApi studentService,
                                Runnable onChange, Consumer<Boolean> loading) {
        this.service = service;
        this.studentService = studentService;
        this.onChange = onChange;
        this.loading = loading;
    }

    public void openForm(CanteenBillingEntryDto original) {
        new SchoolLifeRecordFormDialog<>("canteen.billing", "canteen.billing.dialog.section",
                VaadinIcon.MONEY, CanteenBillingEntryDto.class, original, CanteenBillingDialog::newEntry,
                service::create, service::update, loading, CanteenBillingEntryDto::getId,
                onChange, (dialog, form) -> {
            dialog.addStudentField(form, "studentCode", "canteen.billing.field.student",
                    "canteen.billing.error.student.required", studentService);
            dialog.addDatePicker(form, "transactionDate", "canteen.billing.field.date",
                    "canteen.billing.error.date.required");
            dialog.addEnumField(form, "type", "canteen.billing.field.type",
                    "canteen.billing.error.type.required", IEnumCanteenBillingEntryType.Types.class,
                    "canteen.billing.type.");
            dialog.addBigDecimalField(form, "amount", "canteen.billing.field.amount",
                    "canteen.billing.error.amount.required", BigDecimal.ZERO,
                    "canteen.billing.error.amount.minimum");
            dialog.addTextField(form, "currency", "canteen.billing.field.currency",
                    "canteen.billing.error.currency.required", 3);
            dialog.addTextField(form, "reference", "canteen.billing.field.reference", null, 100);
            dialog.addTextArea(form, "description", "canteen.billing.field.description", 500);
        }).open();
    }

    public void openDetails(CanteenBillingEntryDto dto) {
        new SchoolLifeRecordDetailsDialog(
                "canteen.billing.dialog.details.title", dto.getStudentCode(),
                List.of(
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.TAG,
                                "canteen.billing.field.code", dto.getCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.USER,
                                "canteen.billing.field.student", dto.getStudentCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CALENDAR,
                                "canteen.billing.field.date", dto.getTransactionDate()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.TAG,
                                "canteen.billing.field.type", dto.getType() == null ? null : I18n.t(
                                "canteen.billing.type." + dto.getType().name())),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MONEY,
                                "canteen.billing.field.amount", StudioMoney.format(dto.getAmount())),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.FILE_TEXT,
                                "canteen.billing.field.reference", dto.getReference()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.FILE_TEXT,
                                "canteen.billing.field.description", dto.getDescription()))).open();
    }

    public void openDelete(CanteenBillingEntryMinDto item) {
        new DeleteActionDialog(new DeleteActionDialog.Texts(
                I18n.t("canteen.billing.delete.title"),
                I18n.t("canteen.billing.delete.confirmation", item.getStudentCode()),
                I18n.t("canteen.billing.delete.confirm"),
                I18n.t("canteen.billing.delete.invalid.code"),
                I18n.t("canteen.billing.delete.success"),
                detail -> I18n.t("canteen.billing.delete.error", detail)),
                () -> service.delete(item.getId()), onChange, loading, null).open();
    }

    private static CanteenBillingEntryDto newEntry() {
        CanteenBillingEntryDto dto = new CanteenBillingEntryDto();
        dto.setTransactionDate(LocalDate.now());
        dto.setType(IEnumCanteenBillingEntryType.Types.CHARGE);
        dto.setAmount(BigDecimal.ZERO);
        dto.setCurrency(StudioMoney.currency().isoCode());
        return dto;
    }
}