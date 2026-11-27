package eu.isygoit.ui.edyra.pilot.views.schoollife.canteen.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.CanteenMenuServiceApi;
import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.dto.data.CanteenMenuMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotMoney;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordFormDialog;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Dialog builder for the weekly canteen menu.
 *
 * <p>Design:</p>
 * <ul>
 *   <li>The week picker always snaps to Monday of the chosen week.</li>
 *   <li>The menu title is auto-generated ({@code WEEK34-2027}) and read-only.</li>
 *   <li>Seven day pills (MON…SUN) select the meal day within the week.</li>
 *   <li>The “+” button opens a compact day picker that lets the user create
 *       another menu for a different day of the same week — it opens a fresh
 *       form pre-seeded with that date (id stays null → create path).</li>
 *   <li>{@code published} is rendered as a switch.</li>
 * </ul>
 */
public class CanteenMenuDialogs {

    private final CanteenMenuServiceApi service;
    private final Runnable onChange;
    private final Consumer<Boolean> loading;

    public CanteenMenuDialogs(CanteenMenuServiceApi service, Runnable onChange, Consumer<Boolean> loading) {
        this.service = service;
        this.onChange = onChange;
        this.loading = loading;
    }

    // ---------------------------------------------------------------- openForm

    public void openForm(CanteenMenuDto original) {
        new SchoolLifeRecordFormDialog<>("canteen.menu", "canteen.menu.dialog.section", VaadinIcon.CUTLERY,
                CanteenMenuDto.class, original, CanteenMenuDialogs::newMenu,
                service::create, service::update, loading, CanteenMenuDto::getId, onChange,
                (dialog, form) -> {

                    LocalDate initialDate = resolveInitialDate(original);

                    // 1. Week picker – snaps to Monday on manual input
                    DatePicker weekPicker = dialog.addDatePicker(form, "mealDate",
                            "canteen.menu.field.week", "canteen.menu.error.week.required");
                    weekPicker.addClassName("menu-week-picker");
                    weekPicker.setHelperText(I18n.t("canteen.menu.helper.week"));
                    weekPicker.setValue(initialDate);

                    // 2. Auto-generated, read-only name
                    TextField nameField = dialog.addTextField(form, "title",
                            "canteen.menu.field.name", null, 150);
                    nameField.setReadOnly(true);
                    nameField.addClassName("menu-auto-name");
                    nameField.setValue(formatWeekTitle(initialDate));

                    // 3. Day-of-week pills + "+" (add another day menu for the same week)
                    Map<DayOfWeek, Button> dayButtons = new LinkedHashMap<>();
                    AtomicBoolean programmatic = new AtomicBoolean(false);

                    HorizontalLayout daySelector = buildDaySelector(dayButtons, weekPicker, programmatic);
                    form.add(daySelector);

                    weekPicker.addValueChangeListener(event -> {
                        LocalDate value = event.getValue();
                        if (value == null) {
                            return;
                        }
                        if (!programmatic.get()) {
                            LocalDate monday = mondayOf(value);
                            if (monday != null && !monday.equals(value)) {
                                programmatic.set(true);
                                weekPicker.setValue(monday);
                                programmatic.set(false);
                                return;
                            }
                        }
                        nameField.setValue(formatWeekTitle(value));
                        updateDayHighlight(dayButtons, value);
                    });
                    updateDayHighlight(dayButtons, initialDate);

                    // 4. Description
                    dialog.addRequiredTextArea(form, "description", "canteen.menu.field.description",
                            "canteen.menu.error.description.required", 2000);

                    // 5. Allergens
                    dialog.addTextField(form, "allergens", "canteen.menu.field.allergens", null, 500);

                    // 6. Price
                    dialog.addBigDecimalField(form, "price", "canteen.menu.field.price",
                            "canteen.menu.error.price.required", BigDecimal.ZERO,
                            "canteen.menu.error.price.minimum");

                    // 7. Currency
                    dialog.addTextField(form, "currency", "canteen.menu.field.currency",
                            "canteen.menu.error.currency.required", 3);

                    // 8. Published as a switch
                    Checkbox published = dialog.addCheckbox(form, "published",
                            "canteen.menu.field.published");
                    published.getElement().getThemeList().add("switch");
                }).open();
    }

    // ------------------------------------------------------------- openDetails

    public void openDetails(CanteenMenuDto dto) {
        new SchoolLifeRecordDetailsDialog(
                "canteen.menu.dialog.details.title", dto.getTitle(),
                List.of(
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.TAG,
                                "canteen.menu.field.code", dto.getCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CALENDAR,
                                "canteen.menu.field.date", formatMealDate(dto.getMealDate())),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.FILE_TEXT,
                                "canteen.menu.field.description", dto.getDescription()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.WARNING,
                                "canteen.menu.field.allergens", dto.getAllergens()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MONEY,
                                "canteen.menu.field.price", PilotMoney.format(dto.getPrice())),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CHECK,
                                "canteen.menu.field.published", dto.isPublished()))).open();
    }

    // --------------------------------------------------------------- openDelete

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

    // ================================================================= helpers

    /**
     * Horizontal row of seven day pills plus the “+” shortcut.
     */
    private HorizontalLayout buildDaySelector(Map<DayOfWeek, Button> dayButtons,
                                              DatePicker weekPicker,
                                              AtomicBoolean programmatic) {
        HorizontalLayout row = new HorizontalLayout();
        row.addClassName("menu-day-row");
        row.setPadding(false);
        row.setSpacing(false);

        for (DayOfWeek day : DayOfWeek.values()) {
            Button pill = new Button(day.name().substring(0, 3));
            pill.addClassName("menu-day-btn");
            pill.getElement().setAttribute("title",
                    I18n.t("canteen.menu.day." + day.name().toLowerCase()));
            pill.addClickListener(event -> {
                LocalDate monday = mondayOf(weekPicker.getValue());
                if (monday == null) {
                    return;
                }
                programmatic.set(true);
                weekPicker.setValue(monday.plusDays(day.getValue() - 1L));
                programmatic.set(false);
            });
            dayButtons.put(day, pill);
            row.add(pill);
        }

        // “+” – open a day picker to add another menu for a different day of this week
        Button addRest = new Button(VaadinIcon.PLUS.create());
        addRest.addClassName("menu-day-add-rest");
        addRest.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        addRest.getElement().setAttribute("title", I18n.t("canteen.menu.tooltip.add-rest"));
        addRest.addClickListener(event ->
                openAddDayPicker(mondayOf(weekPicker.getValue()), weekPicker.getValue()));
        row.add(addRest);

        return row;
    }

    /**
     * Compact modal that lists the days of the given week and opens a fresh
     * menu form for the picked day. The currently open day is skipped.
     */
    private void openAddDayPicker(LocalDate monday, LocalDate currentDate) {
        if (monday == null) {
            return;
        }

        Dialog picker = new Dialog();
        picker.addClassName("menu-add-week-dialog");
        picker.setHeaderTitle(I18n.t("canteen.menu.add.week.title"));

        Span hint = new Span(I18n.t("canteen.menu.add.week.hint", formatWeekTitle(monday)));
        hint.addClassName("menu-add-week-hint");

        HorizontalLayout days = new HorizontalLayout();
        days.addClassName("menu-day-row");
        days.addClassName("menu-add-week-row");
        days.setPadding(false);
        days.setSpacing(false);

        for (DayOfWeek day : DayOfWeek.values()) {
            LocalDate candidate = monday.plusDays(day.getValue() - 1L);
            if (candidate.equals(currentDate)) {
                continue;   // skip the day that is already being edited
            }

            Button option = new Button(day.name().substring(0, 3));
            option.addClassName("menu-day-btn");
            option.addClassName("menu-day-add-option");
            option.getElement().setAttribute("title",
                    I18n.t("canteen.menu.day." + day.name().toLowerCase()));
            option.addClickListener(event -> {
                picker.close();
                openForm(newMenuForDate(candidate));
            });
            days.add(option);
        }

        Button cancel = new Button(I18n.t("canteen.menu.add.week.cancel"),
                event -> picker.close());
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        picker.add(hint, days);
        picker.getFooter().add(cancel);
        picker.open();
    }

    /**
     * Highlights the pill that matches the selected date (if any).
     */
    private static void updateDayHighlight(Map<DayOfWeek, Button> dayButtons, LocalDate selectedDate) {
        DayOfWeek selected = selectedDate == null ? null : selectedDate.getDayOfWeek();
        dayButtons.forEach((day, button) -> {
            if (day == selected) {
                button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            } else {
                button.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
            }
        });
    }

    private static LocalDate resolveInitialDate(CanteenMenuDto original) {
        if (original != null && original.getMealDate() != null) {
            return original.getMealDate();
        }
        return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private static LocalDate mondayOf(LocalDate date) {
        return date == null ? null : date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * WEEK34-2027 style name based on ISO week numbering.
     */
    private static String formatWeekTitle(LocalDate date) {
        if (date == null) {
            return "";
        }
        int week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        int year = date.get(IsoFields.WEEK_BASED_YEAR);
        return String.format("WEEK%02d-%d", week, year);
    }

    private static String formatMealDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        String dayName = I18n.t("canteen.menu.day." + date.getDayOfWeek().name().toLowerCase());
        return dayName + " · " + date;
    }

    /**
     * Factory used by the framework to seed the “new” form.
     */
    private static CanteenMenuDto newMenu() {
        return newMenuForDate(LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
    }

    /**
     * Seeds a new menu DTO for a given day (id stays null → create path).
     */
    private static CanteenMenuDto newMenuForDate(LocalDate date) {
        CanteenMenuDto dto = new CanteenMenuDto();
        LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        dto.setMealDate(date);
        dto.setTitle(formatWeekTitle(monday));
        dto.setPrice(BigDecimal.ZERO);
        dto.setCurrency(PilotMoney.currency().isoCode());
        dto.setPublished(false);
        return dto;
    }
}