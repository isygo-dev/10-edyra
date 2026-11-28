package eu.isygoit.ui.edyra.pilot.views.schoollife.canteen.dialog;

import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.CanteenMenuServiceApi;
import eu.isygoit.api.CanteenReservationServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.CanteenMenuMinDto;
import eu.isygoit.dto.data.CanteenReservationDto;
import eu.isygoit.dto.data.CanteenReservationMinDto;
import eu.isygoit.enums.IEnumCanteenReservationStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordFormDialog;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

    public void openForm(CanteenReservationDto original) {
        new SchoolLifeRecordFormDialog<>("canteen.reservation", "canteen.reservation.dialog.section",
                VaadinIcon.CALENDAR_CLOCK, CanteenReservationDto.class, original,
                CanteenReservationDialog::newReservation, service::create, service::update, loading,
                CanteenReservationDto::getId, onChange, (dialog, form) -> {

            dialog.addStudentField(form, "studentCode", "canteen.reservation.field.student",
                    "canteen.reservation.error.student.required", studentService);

            // 1. Date first – drives which menus are offered
            DatePicker mealDatePicker = dialog.addDatePicker(form, "mealDate",
                    "canteen.reservation.field.date",
                    "canteen.reservation.error.date.required");
            // Prevent users from choosing a meal date earlier than today.
            mealDatePicker.setMin(LocalDate.now());

            // 2. Hidden field – bound to menuCode, updated by the select below
            TextField menuCodeField = dialog.addTextField(form, "menuCode",
                    "canteen.reservation.field.menu",
                    "canteen.reservation.error.menu.required", 100);
            menuCodeField.addClassName("menu-code-hidden");

            // 3. Visible menu picker (date · code)
            Select<CanteenMenuMinDto> menuSelect = new Select<>();
            menuSelect.setLabel(I18n.t("canteen.reservation.field.menu"));
            menuSelect.setWidthFull();
            menuSelect.setRequiredIndicatorVisible(true);
            menuSelect.setEmptySelectionAllowed(true);
            menuSelect.setPlaceholder(I18n.t("canteen.reservation.field.menu.placeholder"));
            menuSelect.setItemLabelGenerator(this::formatMenuOption);
            menuSelect.addClassName("menu-code-select");
            form.add(menuSelect);

            // Keep the hidden bound field in sync with the select
            menuSelect.addValueChangeListener(event -> {
                if (event.getValue() == null) {
                    menuCodeField.clear();
                } else {
                    menuCodeField.setValue(event.getValue().getCode());
                }
            });

            // 4. Initial load — show the seven-day window starting at the meal date.
            LocalDate initialDate = original != null && original.getMealDate() != null
                    ? original.getMealDate() : LocalDate.now();
            loadMenus(initialDate, menuSelect, original);

            // 5. Refresh the rolling seven-day window whenever the selected date changes.
            mealDatePicker.addValueChangeListener(event -> {
                LocalDate selectedDate = event.getValue();
                if (selectedDate == null) {
                    menuSelect.clear();
                    menuSelect.setItems(List.of());
                    return;
                }

                // Defensive guard for programmatic value changes.
                // The DatePicker min constraint prevents normal UI selection of past dates.
                if (selectedDate.isBefore(LocalDate.now())) {
                    mealDatePicker.setValue(LocalDate.now());
                    return;
                }

                loadMenus(selectedDate, menuSelect, null);
            });

            // 6. Remaining fields (unchanged)
            dialog.addIntegerField(form, "quantity", "canteen.reservation.field.quantity",
                    "canteen.reservation.error.quantity.required").setMin(1);
            dialog.addEnumField(form, "status", "canteen.reservation.field.status",
                    "canteen.reservation.error.status.required",
                    IEnumCanteenReservationStatus.Types.class,
                    "canteen.reservation.status.");
        }).open();
    }

    // ---------------------------------------------------------------- details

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

    // ----------------------------------------------------------------- delete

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

    // ============================================================== helpers

    /**
     * Loads menus for the seven-day period starting at {@code startDate}
     * (inclusive). The menu API exposes ISO-week lookup, so one or two
     * weekly requests are needed depending on whether the period crosses
     * an ISO-week boundary.
     *
     * <p>If {@code original} contains a menu code, the matching menu is
     * selected when it belongs to the requested date range.</p>
     */
    private void loadMenus(LocalDate startDate, Select<CanteenMenuMinDto> menuSelect,
                           CanteenReservationDto original) {
        if (startDate == null) {
            menuSelect.clear();
            menuSelect.setItems(List.of());
            return;
        }

        LocalDate endDate = startDate.plusDays(6);
        try {
            Map<String, CanteenMenuMinDto> menusByKey = new LinkedHashMap<>();

            addMenusForWeek(startDate, startDate, endDate, menusByKey);

            // A rolling seven-day period can span at most two ISO weeks.
            if (!mondayOf(startDate).equals(mondayOf(endDate))) {
                addMenusForWeek(endDate, startDate, endDate, menusByKey);
            }

            List<CanteenMenuMinDto> menus = new ArrayList<>(menusByKey.values());
            menuSelect.setItems(menus);

            if (original != null && original.getMenuCode() != null) {
                menus.stream()
                        .filter(menu -> Objects.equals(menu.getCode(), original.getMenuCode()))
                        .findFirst()
                        .ifPresentOrElse(menuSelect::setValue, menuSelect::clear);
            } else {
                menuSelect.clear();
            }
        } catch (Exception exception) {
            log.error("Cannot load canteen menus from {} to {}", startDate, endDate, exception);
            menuSelect.clear();
            menuSelect.setItems(List.of());
            Notification.show(
                            I18n.t("canteen.reservation.menu.load.error", exception.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    /**
     * Fetches the ISO week containing {@code weekDate} and adds only menus
     * whose meal dates fall inside the requested seven-day window.
     */
    private void addMenusForWeek(LocalDate weekDate,
                                 LocalDate startDate,
                                 LocalDate endDate,
                                 Map<String, CanteenMenuMinDto> menusByKey) {
        var response = menuService.findByWeek(weekDate);
        List<CanteenMenuMinDto> weeklyMenus = response != null && response.getBody() != null
                ? response.getBody() : List.of();

        for (CanteenMenuMinDto menu : weeklyMenus) {
            if (menu == null || menu.getMealDate() == null
                    || menu.getMealDate().isBefore(startDate)
                    || menu.getMealDate().isAfter(endDate)) {
                continue;
            }

            String key = menu.getMealDate() + "|" + Objects.toString(menu.getCode(), "");
            menusByKey.putIfAbsent(key, menu);
        }
    }

    private static LocalDate mondayOf(LocalDate date) {
        return date.with(java.time.temporal.TemporalAdjusters.previousOrSame(
                java.time.DayOfWeek.MONDAY));
    }

    private String formatMenuOption(CanteenMenuMinDto menu) {
        if (menu == null) {
            return "";
        }
        return menu.getMealDate() + " · " + menu.getCode();
    }

    private static CanteenReservationDto newReservation() {
        CanteenReservationDto dto = new CanteenReservationDto();
        dto.setMealDate(LocalDate.now());
        dto.setQuantity(1);
        dto.setStatus(IEnumCanteenReservationStatus.Types.RESERVED);
        return dto;
    }
}