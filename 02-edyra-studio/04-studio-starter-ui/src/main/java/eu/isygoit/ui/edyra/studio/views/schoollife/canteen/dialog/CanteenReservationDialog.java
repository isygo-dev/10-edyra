package eu.isygoit.ui.edyra.studio.views.schoollife.canteen.dialog;

import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.CanteenMenuServiceApi;
import eu.isygoit.api.CanteenReservationServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.dto.data.CanteenMenuMinDto;
import eu.isygoit.dto.data.CanteenReservationDto;
import eu.isygoit.dto.data.CanteenReservationMinDto;
import eu.isygoit.enums.IEnumCanteenReservationStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.dialog.SchoolLifeRecordDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.dialog.SchoolLifeRecordFormDialog;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

@Slf4j
public class CanteenReservationDialog {

    private final CanteenReservationServiceApi service;
    private final StudentServiceApi studentService;
    private final CanteenMenuServiceApi menuService;
    private final Runnable onChange;
    private final Consumer<Boolean> loading;

    public CanteenReservationDialog(CanteenReservationServiceApi service,
                                    StudentServiceApi studentService,
                                    CanteenMenuServiceApi menuService,
                                    Runnable onChange,
                                    Consumer<Boolean> loading) {
        this.service = service;
        this.studentService = studentService;
        this.menuService = menuService;
        this.onChange = onChange;
        this.loading = loading;
    }

    // ---------------------------------------------------------------- openForm

    private static CanteenReservationDto newReservation() {
        CanteenReservationDto dto = new CanteenReservationDto();
        dto.setMealDate(LocalDate.now());
        dto.setQuantity(1);
        dto.setStatus(IEnumCanteenReservationStatus.Types.RESERVED);
        return dto;
    }

    // ---------------------------------------------------------------- details

    public void openForm(CanteenReservationDto original) {
        new SchoolLifeRecordFormDialog<>("canteen.reservation", "canteen.reservation.dialog.section",
                VaadinIcon.CALENDAR_CLOCK, CanteenReservationDto.class, original,
                CanteenReservationDialog::newReservation, service::create, service::update, loading,
                CanteenReservationDto::getId, onChange, (dialog, form) -> {

            // ---------------------------------------------------------------
            // 1. Student — mandatory (binder)
            // ---------------------------------------------------------------
            dialog.addStudentField(form, "studentCode", "canteen.reservation.field.student",
                    "canteen.reservation.error.student.required", studentService);

            // ---------------------------------------------------------------
            // 2. Day — mandatory (binder), cannot be in the past
            // ---------------------------------------------------------------
            DatePicker mealDatePicker = dialog.addDatePicker(form, "mealDate",
                    "canteen.reservation.field.date",
                    "canteen.reservation.error.date.required");
            mealDatePicker.setMin(LocalDate.now());
            mealDatePicker.addClassName("reservation-date-picker");

            // ---------------------------------------------------------------
            // 3. Menu — hidden bound field (framework validation) + visible
            //    Select + description panel underneath.
            // ---------------------------------------------------------------
            TextField menuCodeField = dialog.addTextField(form, "menuCode",
                    "canteen.reservation.field.menu",
                    "canteen.reservation.error.menu.required", 100);
            menuCodeField.addClassName("menu-code-hidden");

            Select<CanteenMenuMinDto> menuSelect = new Select<>();
            menuSelect.setLabel(I18n.t("canteen.reservation.field.menu"));
            menuSelect.setWidthFull();
            menuSelect.setRequiredIndicatorVisible(true);
            menuSelect.setEmptySelectionAllowed(true);
            menuSelect.setPlaceholder(I18n.t("canteen.reservation.field.menu.placeholder"));
            menuSelect.setItemLabelGenerator(this::formatMenuOption);
            menuSelect.addClassName("menu-code-select");
            form.add(menuSelect);

            // Description card — hidden until a menu is picked
            TextArea menuDescription = new TextArea(
                    I18n.t("canteen.reservation.field.menu.description"));
            menuDescription.setReadOnly(true);
            menuDescription.setWidthFull();
            menuDescription.setVisible(false);
            menuDescription.addClassName("menu-description-panel");
            form.add(menuDescription);

            // Select → hidden bound field + description refresh
            menuSelect.addValueChangeListener(event -> {
                CanteenMenuMinDto selected = event.getValue();
                if (selected == null) {
                    menuCodeField.clear();
                    menuDescription.setValue("");
                    menuDescription.setVisible(false);
                    return;
                }
                menuCodeField.setValue(selected.getCode());
                menuSelect.setInvalid(false);
                menuSelect.setErrorMessage(null);
                loadMenuDescription(selected.getId(), menuDescription);
            });

            // Inline "menu is required" feedback on blur
            menuSelect.addBlurListener(event -> {
                if (menuSelect.getValue() == null) {
                    menuSelect.setInvalid(true);
                    menuSelect.setErrorMessage(
                            I18n.t("canteen.reservation.error.menu.required"));
                }
            });

            // ---------------------------------------------------------------
            // 4. Initial load — selected day's menus only
            // ---------------------------------------------------------------
            LocalDate initialDate = original != null && original.getMealDate() != null
                    ? original.getMealDate() : LocalDate.now();
            loadMenus(initialDate, menuSelect, original);

            mealDatePicker.addValueChangeListener(event ->
                    loadMenus(event.getValue(), menuSelect, null));

            // ---------------------------------------------------------------
            // 5. Quantity — mandatory, minimum 1 (binder)
            // ---------------------------------------------------------------
            dialog.addIntegerField(form, "quantity", "canteen.reservation.field.quantity",
                    "canteen.reservation.error.quantity.required").setMin(1);

            // ---------------------------------------------------------------
            // 6. Status — mandatory (binder)
            // ---------------------------------------------------------------
            dialog.addEnumField(form, "status", "canteen.reservation.field.status",
                    "canteen.reservation.error.status.required",
                    IEnumCanteenReservationStatus.Types.class,
                    "canteen.reservation.status.");
        }).open();
    }

    // ----------------------------------------------------------------- delete

    public void openDetails(CanteenReservationDto dto) {
        new SchoolLifeRecordDetailsDialog(
                "canteen.reservation.dialog.details.title", dto.getStudentCode(),
                List.of(
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.TAG,
                                "canteen.reservation.field.code", dto.getCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.USER,
                                "canteen.reservation.field.student", dto.getStudentCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MENU,
                                "canteen.reservation.field.menu", dto.getMenuCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CALENDAR,
                                "canteen.reservation.field.date", dto.getMealDate()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CALC,
                                "canteen.reservation.field.quantity", dto.getQuantity()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CHECK,
                                "canteen.reservation.field.status",
                                dto.getStatus() == null ? null
                                        : I18n.t("canteen.reservation.status." + dto.getStatus().name()))))
                .open();
    }

    // ============================================================== helpers

    public void openDelete(CanteenReservationMinDto item) {
        new DeleteActionDialog(new DeleteActionDialog.Texts(
                I18n.t("canteen.reservation.delete.title"),
                I18n.t("canteen.reservation.delete.confirmation", item.getStudentCode()),
                I18n.t("canteen.reservation.delete.confirm"),
                I18n.t("canteen.reservation.delete.invalid.code"),
                I18n.t("canteen.reservation.delete.success"),
                detail -> I18n.t("canteen.reservation.delete.error", detail)),
                () -> service.delete(item.getId()), onChange, loading, null).open();
    }

    /**
     * Loads the ISO week containing {@code selectedDate} in a single API call,
     * keeps only the menus whose {@code mealDate} equals that day, and pushes
     * them into the select. If {@code original} carries a {@code menuCode}
     * that matches one of the loaded menus, it is auto-selected (which in turn
     * fires the description loader).
     */
    private void loadMenus(LocalDate selectedDate, Select<CanteenMenuMinDto> menuSelect,
                           CanteenReservationDto original) {
        if (selectedDate == null) {
            menuSelect.clear();
            menuSelect.setItems(List.of());
            menuSelect.setPlaceholder(I18n.t("canteen.reservation.field.menu.placeholder"));
            return;
        }

        try {
            var response = menuService.findByWeek(selectedDate);
            List<CanteenMenuMinDto> weeklyMenus = response != null && response.getBody() != null
                    ? response.getBody() : List.of();

            List<CanteenMenuMinDto> dayMenus = weeklyMenus.stream()
                    .filter(Objects::nonNull)
                    .filter(menu -> selectedDate.equals(menu.getMealDate()))
                    .toList();

            menuSelect.setItems(dayMenus);
            menuSelect.setPlaceholder(dayMenus.isEmpty()
                    ? I18n.t("canteen.reservation.menu.empty")
                    : I18n.t("canteen.reservation.field.menu.placeholder"));

            if (original != null && original.getMenuCode() != null) {
                dayMenus.stream()
                        .filter(menu -> Objects.equals(menu.getCode(), original.getMenuCode()))
                        .findFirst()
                        .ifPresentOrElse(menuSelect::setValue, menuSelect::clear);
            } else {
                menuSelect.clear();
            }
        } catch (Exception exception) {
            log.error("Cannot load canteen menus for {}", selectedDate, exception);
            menuSelect.clear();
            menuSelect.setItems(List.of());
            Notification.show(
                            I18n.t("canteen.reservation.menu.load.error", exception.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    /**
     * Fetches the full menu by id and renders its description in the
     * read‑only panel. The panel hides itself on error or empty result.
     */
    private void loadMenuDescription(Long menuId, TextArea descriptionArea) {
        if (menuId == null) {
            descriptionArea.setValue("");
            descriptionArea.setVisible(false);
            return;
        }
        try {
            var response = menuService.findById(menuId);
            CanteenMenuDto menu = response != null ? response.getBody() : null;
            String description = menu != null ? menu.getDescription() : null;

            if (description == null || description.isBlank()) {
                descriptionArea.setValue(I18n.t("canteen.reservation.menu.no.description"));
            } else {
                descriptionArea.setValue(description);
            }
            descriptionArea.setVisible(true);
        } catch (Exception exception) {
            log.warn("Cannot load menu description for id {}", menuId, exception);
            descriptionArea.setValue("");
            descriptionArea.setVisible(false);
        }
    }

    private String formatMenuOption(CanteenMenuMinDto menu) {
        if (menu == null) {
            return "";
        }
        return menu.getMealDate() + " · " + menu.getCode();
    }
}