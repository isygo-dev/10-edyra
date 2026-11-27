package eu.isygoit.ui.edyra.pilot.views.schoollife.canteen.dialog;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.CanteenMenuServiceApi;
import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.dto.data.CanteenMenuMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotMoney;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordFormDialog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class CanteenMenuDialogs {

    private final CanteenMenuServiceApi service;
    private final Runnable onChange;
    private final Consumer<Boolean> loading;

    public CanteenMenuDialogs(CanteenMenuServiceApi service, Runnable onChange, Consumer<Boolean> loading) {
        this.service = service;
        this.onChange = onChange;
        this.loading = loading;
    }

    public void openForm(CanteenMenuDto original) {
        new SchoolLifeRecordFormDialog<>("canteen.menu", "canteen.menu.dialog.section", VaadinIcon.CUTLERY,
                CanteenMenuDto.class, original, CanteenMenuDialogs::newMenu, service::create, service::update,
                loading, CanteenMenuDto::getId, onChange, (dialog, form) -> {
            dialog.addTextField(form, "title", "canteen.menu.field.title",
                    "canteen.menu.error.title.required", 150);
            dialog.addDatePicker(form, "mealDate", "canteen.menu.field.date",
                    "canteen.menu.error.date.required");
            dialog.addRequiredTextArea(form, "description", "canteen.menu.field.description",
                    "canteen.menu.error.description.required", 2000);
            dialog.addTextField(form, "allergens", "canteen.menu.field.allergens", null, 500);
            dialog.addBigDecimalField(form, "price", "canteen.menu.field.price",
                    "canteen.menu.error.price.required", BigDecimal.ZERO,
                    "canteen.menu.error.price.minimum");
            dialog.addTextField(form, "currency", "canteen.menu.field.currency",
                    "canteen.menu.error.currency.required", 3);
            dialog.addCheckbox(form, "published", "canteen.menu.field.published");
        }).open();
    }

    public void openDetails(CanteenMenuDto dto) {
        new SchoolLifeRecordDetailsDialog(
                "canteen.menu.dialog.details.title", dto.getTitle(),
                List.of(
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.TAG,
                                "canteen.menu.field.code", dto.getCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CALENDAR,
                                "canteen.menu.field.date", dto.getMealDate()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.FILE_TEXT,
                                "canteen.menu.field.description", dto.getDescription()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.WARNING,
                                "canteen.menu.field.allergens", dto.getAllergens()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MONEY,
                                "canteen.menu.field.price", PilotMoney.format(dto.getPrice())),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CHECK,
                                "canteen.menu.field.published", dto.isPublished()))).open();
    }

    public void openDelete(CanteenMenuMinDto item) {
        new DeleteActionDialog(new DeleteActionDialog.Texts(
                I18n.t("canteen.menu.delete.title"),
                I18n.t("canteen.menu.delete.confirmation", item.getTitle()),
                I18n.t("canteen.menu.delete.confirm"),
                I18n.t("canteen.menu.delete.invalid.code"),
                I18n.t("canteen.menu.delete.success"),
                detail -> I18n.t("canteen.menu.delete.error", detail)),
                () -> service.delete(item.getId()), onChange, loading, null).open();
    }

    private static CanteenMenuDto newMenu() {
        CanteenMenuDto dto = new CanteenMenuDto();
        dto.setMealDate(LocalDate.now());
        dto.setPrice(BigDecimal.ZERO);
        dto.setCurrency(PilotMoney.currency().isoCode());
        return dto;
    }
}