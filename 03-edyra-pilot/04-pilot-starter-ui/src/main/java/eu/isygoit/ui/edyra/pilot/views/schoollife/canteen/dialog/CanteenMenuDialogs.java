package eu.isygoit.ui.edyra.pilot.views.schoollife.canteen.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Dialog builder for the weekly canteen menu.
 *
 * <p>Two flows:</p>
 * <ul>
 *   <li><b>Edit</b> (existing record): single‑day form, exactly one set of
 *       fields plus the day‑of‑week pill row.</li>
 *   <li><b>Create</b> (no id): multi‑section form. The first section uses the
 *       standard bound fields; the “+ Add another day” button appends raw
 *       {@link DaySection} cards inside the same dialog. On save, the wrapper
 *       creates every filled section as its own {@link CanteenMenuDto}.</li>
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

    // ------------------------------------------------------------------ entry

    public void openForm(CanteenMenuDto original) {
        if (original != null && original.getId() != null) {
            openEditForm(original);
        } else {
            openCreateForm();
        }
    }

    // ------------------------------------------------------------- edit form

    private void openEditForm(CanteenMenuDto original) {
        new SchoolLifeRecordFormDialog<>("canteen.menu", "canteen.menu.dialog.section",
                VaadinIcon.CUTLERY, CanteenMenuDto.class, original, CanteenMenuDialogs::newMenu,
                service::create, service::update, loading, CanteenMenuDto::getId, onChange,
                (dialog, form) -> {
                    LocalDate initialDate = resolveInitialDate(original);

                    DatePicker weekPicker = dialog.addDatePicker(form, "mealDate",
                            "canteen.menu.field.week", "canteen.menu.error.week.required");
                    weekPicker.addClassName("menu-week-picker");
                    weekPicker.setHelperText(I18n.t("canteen.menu.helper.week"));
                    weekPicker.setValue(initialDate);

                    TextField nameField = dialog.addTextField(form, "title",
                            "canteen.menu.field.name", null, 150);
                    nameField.setReadOnly(true);
                    nameField.addClassName("menu-auto-name");
                    nameField.setValue(formatWeekTitle(initialDate));

                    Map<DayOfWeek, Button> pills = new LinkedHashMap<>();
                    form.add(buildPillRow(pills, weekPicker));
                    updateDayHighlight(pills, initialDate);

                    weekPicker.addValueChangeListener(event -> {
                        LocalDate v = event.getValue();
                        if (v == null) return;
                        LocalDate monday = mondayOf(v);
                        if (monday != null && !monday.equals(v)) {
                            weekPicker.setValue(monday);
                            return;
                        }
                        nameField.setValue(formatWeekTitle(v));
                        updateDayHighlight(pills, v);
                    });

                    dialog.addRequiredTextArea(form, "description",
                            "canteen.menu.field.description",
                            "canteen.menu.error.description.required", 2000);
                    dialog.addTextField(form, "allergens", "canteen.menu.field.allergens",
                            null, 500);
                    dialog.addBigDecimalField(form, "price", "canteen.menu.field.price",
                            "canteen.menu.error.price.required", BigDecimal.ZERO,
                            "canteen.menu.error.price.minimum");
                    dialog.addTextField(form, "currency", "canteen.menu.field.currency",
                            "canteen.menu.error.currency.required", 3);
                    Checkbox published = dialog.addCheckbox(form, "published",
                            "canteen.menu.field.published");
                    published.getElement().getThemeList().add("switch");
                }).open();
    }

    // ----------------------------------------------------------- create form

    private void openCreateForm() {
        final List<DaySection> extraSections = new ArrayList<>();

        new SchoolLifeRecordFormDialog<>("canteen.menu", "canteen.menu.dialog.section",
                VaadinIcon.CUTLERY, CanteenMenuDto.class, null, CanteenMenuDialogs::newMenu,
                dto -> {
                    var response = service.create(dto);
                    for (DaySection section : extraSections) {
                        CanteenMenuDto extra = section.toDto(dto);
                        if (extra != null) {
                            service.create(extra);
                        }
                    }
                    return response;
                },
                service::update, loading, CanteenMenuDto::getId, onChange,
                (dialog, form) -> {
                    LocalDate initialDate = resolveInitialDate(null);

                    DatePicker weekPicker = dialog.addDatePicker(form, "mealDate",
                            "canteen.menu.field.week", "canteen.menu.error.week.required");
                    weekPicker.addClassName("menu-week-picker");
                    weekPicker.setHelperText(I18n.t("canteen.menu.helper.week"));
                    weekPicker.setValue(initialDate);

                    TextField nameField = dialog.addTextField(form, "title",
                            "canteen.menu.field.name", null, 150);
                    nameField.setReadOnly(true);
                    nameField.addClassName("menu-auto-name");
                    nameField.setValue(formatWeekTitle(initialDate));

                    Map<DayOfWeek, Button> primaryPills = new LinkedHashMap<>();
                    form.add(buildPillRow(primaryPills, weekPicker));
                    updateDayHighlight(primaryPills, initialDate);

                    weekPicker.addValueChangeListener(event -> {
                        LocalDate v = event.getValue();
                        if (v == null) return;
                        LocalDate monday = mondayOf(v);
                        if (monday != null && !monday.equals(v)) {
                            weekPicker.setValue(monday);
                            return;
                        }
                        nameField.setValue(formatWeekTitle(v));
                        updateDayHighlight(primaryPills, v);
                    });

                    dialog.addRequiredTextArea(form, "description",
                            "canteen.menu.field.description",
                            "canteen.menu.error.description.required", 2000);
                    dialog.addTextField(form, "allergens", "canteen.menu.field.allergens",
                            null, 500);
                    dialog.addBigDecimalField(form, "price", "canteen.menu.field.price",
                            "canteen.menu.error.price.required", BigDecimal.ZERO,
                            "canteen.menu.error.price.minimum");
                    dialog.addTextField(form, "currency", "canteen.menu.field.currency",
                            "canteen.menu.error.currency.required", 3);
                    Checkbox published = dialog.addCheckbox(form, "published",
                            "canteen.menu.field.published");
                    published.getElement().getThemeList().add("switch");

                    // Container where extra day sections are appended
                    VerticalLayout extraContainer = new VerticalLayout();
                    extraContainer.setPadding(false);
                    extraContainer.setSpacing(true);
                    extraContainer.addClassName("menu-extra-sections");
                    form.add(extraContainer);

                    // "+" — appends a new section inside the same dialog
                    Button addDayBtn = new Button(I18n.t("canteen.menu.add.day"),
                            VaadinIcon.PLUS.create());
                    addDayBtn.addClassName("menu-add-day-btn");
                    addDayBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                    addDayBtn.addClickListener(event -> {
                        LocalDate primaryDate = weekPicker.getValue();
                        DayOfWeek excluded = primaryDate == null ? null : primaryDate.getDayOfWeek();
                        DaySection section = new DaySection(extraSections, excluded);
                        extraSections.add(section);
                        extraContainer.add(section.getCard());
                    });
                    form.add(addDayBtn);
                }).open();
    }

    // --------------------------------------------------------------- details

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

    // ---------------------------------------------------------------- delete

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

    // ============================================================= helpers

    /**
     * Horizontal row of seven day pills. Clicking a pill snaps the week picker
     * to that day of the current week.
     */
    private HorizontalLayout buildPillRow(Map<DayOfWeek, Button> dayButtons, DatePicker weekPicker) {
        HorizontalLayout row = new HorizontalLayout();
        row.addClassName("menu-day-row");
        row.setPadding(false);
        row.setSpacing(false);

        AtomicBoolean programmatic = new AtomicBoolean(false);

        for (DayOfWeek day : DayOfWeek.values()) {
            Button pill = new Button(day.name().substring(0, 3));
            pill.addClassName("menu-day-btn");
            pill.getElement().setAttribute("title",
                    I18n.t("canteen.menu.day." + day.name().toLowerCase()));
            pill.addClickListener(event -> {
                LocalDate monday = mondayOf(weekPicker.getValue());
                if (monday == null) return;
                programmatic.set(true);
                weekPicker.setValue(monday.plusDays(day.getValue() - 1L));
                programmatic.set(false);
            });
            dayButtons.put(day, pill);
            row.add(pill);
        }
        return row;
    }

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

    private static String formatWeekTitle(LocalDate date) {
        if (date == null) return "";
        int week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        int year = date.get(IsoFields.WEEK_BASED_YEAR);
        return String.format("WEEK%02d-%d", week, year);
    }

    private static String formatMealDate(LocalDate date) {
        if (date == null) return null;
        String dayName = I18n.t("canteen.menu.day." + date.getDayOfWeek().name().toLowerCase());
        return dayName + " · " + date;
    }

    private static CanteenMenuDto newMenu() {
        return newMenuForDate(LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
    }

    private static CanteenMenuDto newMenuForDate(LocalDate date) {
        CanteenMenuDto dto = new CanteenMenuDto();
        dto.setMealDate(date);
        dto.setTitle(formatWeekTitle(mondayOf(date)));
        dto.setPrice(BigDecimal.ZERO);
        dto.setCurrency(PilotMoney.currency().isoCode());
        dto.setPublished(false);
        return dto;
    }

    // --------------------------------------------------------- DaySection

    /**
     * One day card shown under the primary section. Holds its own raw fields
     * and is converted to a fresh {@link CanteenMenuDto} on save.
     */
    private static class DaySection {

        private final VerticalLayout card;
        private final Map<DayOfWeek, Button> pillButtons = new LinkedHashMap<>();
        private final TextArea description;
        private final TextField allergens;
        private final BigDecimalField price;
        private final TextField currency;
        private final Checkbox published;

        private DayOfWeek selectedDay;

        DaySection(List<DaySection> siblings, DayOfWeek excluded) {
            this.selectedDay = firstUnusedDay(siblings, excluded);

            card = new VerticalLayout();
            card.addClassName("menu-day-section-card");
            card.setPadding(true);
            card.setSpacing(true);
            card.setWidthFull();

            // Header: day pills + remove
            HorizontalLayout header = new HorizontalLayout();
            header.setWidthFull();
            header.setAlignItems(FlexComponent.Alignment.CENTER);
            header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
            header.addClassName("menu-day-section-header");

            HorizontalLayout pillRow = new HorizontalLayout();
            pillRow.setPadding(false);
            pillRow.setSpacing(false);
            pillRow.addClassName("menu-day-row");

            for (DayOfWeek day : DayOfWeek.values()) {
                Button pill = new Button(day.name().substring(0, 3));
                pill.addClassName("menu-day-btn");
                pill.getElement().setAttribute("title",
                        I18n.t("canteen.menu.day." + day.name().toLowerCase()));
                pill.addClickListener(event -> {
                    selectedDay = day;
                    highlight(day);
                });
                pillButtons.put(day, pill);
                pillRow.add(pill);
            }
            highlight(selectedDay);

            Button remove = new Button(VaadinIcon.TRASH.create());
            remove.addClassName("menu-remove-day-btn");
            remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_ERROR);
            remove.getElement().setAttribute("title", I18n.t("canteen.menu.remove.day"));
            remove.addClickListener(event -> {
                siblings.remove(this);
                card.getElement().removeFromParent();
            });

            header.add(pillRow, remove);

            description = new TextArea(I18n.t("canteen.menu.field.description"));
            description.setWidthFull();
            description.setMaxLength(2000);
            description.setRequired(true);

            allergens = new TextField(I18n.t("canteen.menu.field.allergens"));
            allergens.setWidthFull();
            allergens.setMaxLength(500);

            price = new BigDecimalField(I18n.t("canteen.menu.field.price"));
            price.setValue(BigDecimal.ZERO);
            price.setWidthFull();

            currency = new TextField(I18n.t("canteen.menu.field.currency"));
            currency.setMaxLength(3);
            currency.setValue(PilotMoney.currency().isoCode());

            HorizontalLayout priceRow = new HorizontalLayout(price, currency);
            priceRow.setWidthFull();
            priceRow.setFlexGrow(2, price);
            priceRow.setFlexGrow(1, currency);

            published = new Checkbox(I18n.t("canteen.menu.field.published"));
            published.getElement().getThemeList().add("switch");

            card.add(header, description, allergens, priceRow, published);
        }

        private void highlight(DayOfWeek day) {
            pillButtons.forEach((d, b) -> {
                if (d == day) b.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                else b.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
            });
        }

        private static DayOfWeek firstUnusedDay(List<DaySection> siblings, DayOfWeek excluded) {
            for (DayOfWeek d : DayOfWeek.values()) {
                if (d == excluded) continue;
                boolean used = siblings.stream().anyMatch(s -> s.selectedDay == d);
                if (!used) return d;
            }
            return DayOfWeek.MONDAY;
        }

        Component getCard() {
            return card;
        }

        /** A section is saved only when the user actually typed a description. */
        boolean shouldSave() {
            String v = description.getValue();
            return v != null && !v.isBlank();
        }

        CanteenMenuDto toDto(CanteenMenuDto primary) {
            if (!shouldSave()) return null;
            LocalDate monday = mondayOf(primary.getMealDate());
            if (monday == null) return null;

            CanteenMenuDto dto = new CanteenMenuDto();
            dto.setMealDate(monday.plusDays(selectedDay.getValue() - 1L));
            dto.setTitle(primary.getTitle());
            dto.setDescription(description.getValue());
            dto.setAllergens(allergens.getValue());
            dto.setPrice(price.getValue() != null ? price.getValue() : BigDecimal.ZERO);
            dto.setCurrency(currency.getValue());
            dto.setPublished(published.getValue());
            return dto;
        }
    }
}