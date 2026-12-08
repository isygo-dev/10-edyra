package eu.isygoit.ui.edyra.studio.views.lessonplans;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.dto.data.TeacherLessonPlanStepDto;
import eu.isygoit.enums.IEnumLessonStepType;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the steps of a lesson plan: add, edit, reorder (up/down buttons, usable with the keyboard) and remove steps,
 * with a running total of minutes compared with the planned duration. The order on screen is the order of the
 * lesson. The total is advice: it never blocks saving.
 */
class LessonPlanStepsEditor extends Div {

    static final int MAX_STEPS = 30;
    static final String TYPE_PREFIX = "edyra.studio.plan.step.type";

    private final List<StepRow> rows = new ArrayList<>();
    private final Div list = new Div();
    private final Span total = new Span();
    private final Span empty = new Span(I18n.t("edyra.studio.plans.steps.empty"));
    private final Button add = new Button(I18n.t("edyra.studio.plans.steps.add"), VaadinIcon.PLUS.create());
    private Integer targetMinutes;

    LessonPlanStepsEditor() {
        addClassName("studio-steps");
        setWidthFull();

        Span heading = new Span(I18n.t("edyra.studio.plans.steps.title"));
        heading.addClassName("studio-steps__heading");
        total.addClassName("studio-steps__total");
        total.getElement().setAttribute("role", "status");
        Div header = new Div(heading, total);
        header.addClassName("studio-steps__header");

        empty.addClassName("studio-steps__empty");
        list.addClassName("studio-steps__list");
        add.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        add.addClickListener(event -> addStep(null, true));

        add(header, empty, list, add);
        refresh();
    }

    /**
     * Replaces the steps shown.
     */
    void setSteps(List<TeacherLessonPlanStepDto> steps) {
        rows.clear();
        if (steps != null) {
            steps.forEach(step -> rows.add(new StepRow(step)));
        }
        refresh();
    }

    /**
     * The steps as typed, in order. Titles are trimmed; call {@link #firstInvalid()} first.
     */
    List<TeacherLessonPlanStepDto> getSteps() {
        return rows.stream().map(StepRow::toDto).toList();
    }

    /**
     * Marks the first step without a title as invalid and returns true when there is one.
     */
    boolean hasInvalidStep() {
        for (StepRow row : rows) {
            if (row.title.isEmpty() || row.title.getValue().isBlank()) {
                row.title.setInvalid(true);
                row.title.setErrorMessage(I18n.t("edyra.studio.field.required"));
                row.title.focus();
                return true;
            }
        }
        return false;
    }

    /**
     * The duration planned for the lesson, to compare with the sum of the steps; null for none.
     */
    void setTargetMinutes(Integer minutes) {
        this.targetMinutes = minutes;
        updateTotal();
    }

    private void addStep(TeacherLessonPlanStepDto step, boolean focus) {
        if (rows.size() >= MAX_STEPS) {
            return;
        }
        StepRow row = new StepRow(step != null ? step : TeacherLessonPlanStepDto.builder()
                .activityType(IEnumLessonStepType.Types.PRACTICE).build());
        rows.add(row);
        refresh();
        if (focus) {
            row.title.focus();
        }
    }

    private void move(StepRow row, int offset) {
        int index = rows.indexOf(row);
        int target = index + offset;
        if (index < 0 || target < 0 || target >= rows.size()) {
            return;
        }
        rows.remove(index);
        rows.add(target, row);
        refresh();
    }

    private void remove(StepRow row) {
        rows.remove(row);
        refresh();
    }

    private void refresh() {
        list.removeAll();
        for (int i = 0; i < rows.size(); i++) {
            StepRow row = rows.get(i);
            row.number.setText(Integer.toString(i + 1));
            row.up.setEnabled(i > 0);
            row.down.setEnabled(i < rows.size() - 1);
            list.add(row.layout);
        }
        empty.setVisible(rows.isEmpty());
        add.setEnabled(rows.size() < MAX_STEPS);
        updateTotal();
    }

    private void updateTotal() {
        int sum = rows.stream().map(r -> r.minutes.getValue()).filter(v -> v != null).mapToInt(Integer::intValue).sum();
        boolean over = targetMinutes != null && sum > targetMinutes;
        if (rows.isEmpty()) {
            total.setText("");
        } else if (targetMinutes == null) {
            total.setText(I18n.t("edyra.studio.plans.steps.total", sum));
        } else {
            total.setText(I18n.t("edyra.studio.plans.steps.total.of", sum, targetMinutes));
        }
        total.getElement().getClassList().set("studio-steps__total--over", over);
        total.getElement().setAttribute("title",
                over ? I18n.t("edyra.studio.plans.steps.over") : "");
    }

    /**
     * One editable step.
     */
    private final class StepRow {

        final Div layout = new Div();
        final Span number = new Span();
        final TextField title = new TextField();
        final ComboBox<IEnumLessonStepType.Types> type = new ComboBox<>();
        final IntegerField minutes = new IntegerField();
        final TextArea description = new TextArea();
        final Button up = iconButton(VaadinIcon.ARROW_UP, "edyra.studio.plans.steps.up");
        final Button down = iconButton(VaadinIcon.ARROW_DOWN, "edyra.studio.plans.steps.down");
        final Button delete = iconButton(VaadinIcon.TRASH, "edyra.studio.plans.steps.remove");

        StepRow(TeacherLessonPlanStepDto step) {
            layout.addClassName("studio-steps__row");
            layout.getElement().setAttribute("role", "group");
            number.addClassName("studio-steps__number");

            title.setPlaceholder(I18n.t("edyra.studio.plans.steps.field.title"));
            title.getElement().setAttribute("aria-label", I18n.t("edyra.studio.plans.steps.field.title"));
            title.setMaxLength(100);
            title.addClassName("studio-steps__title");
            title.setValue(step.getTitle() == null ? "" : step.getTitle());
            title.addValueChangeListener(event -> title.setInvalid(false));

            type.setItems(IEnumLessonStepType.Types.values());
            type.setItemLabelGenerator(value -> I18n.t(TYPE_PREFIX + "." + value.name()));
            type.getElement().setAttribute("aria-label", I18n.t("edyra.studio.plans.steps.field.type"));
            type.setAllowCustomValue(false);
            type.setValue(step.getActivityType() == null ? IEnumLessonStepType.Types.PRACTICE
                    : step.getActivityType());
            type.addClassName("studio-steps__type");

            minutes.setMin(1);
            minutes.setMax(600);
            minutes.setPlaceholder(I18n.t("edyra.studio.plans.minutes.unit"));
            minutes.getElement().setAttribute("aria-label", I18n.t("edyra.studio.plans.steps.field.minutes"));
            minutes.setValue(step.getMinutes());
            minutes.setValueChangeMode(ValueChangeMode.EAGER);
            minutes.addClassName("studio-steps__minutes");
            minutes.addValueChangeListener(event -> updateTotal());

            description.setPlaceholder(I18n.t("edyra.studio.plans.steps.field.description"));
            description.getElement().setAttribute("aria-label",
                    I18n.t("edyra.studio.plans.steps.field.description"));
            description.setMaxLength(1000);
            description.setMinHeight("3.5rem");
            description.setWidthFull();
            description.setValue(step.getDescription() == null ? "" : step.getDescription());

            up.addClickListener(event -> move(this, -1));
            down.addClickListener(event -> move(this, 1));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
            delete.addClickListener(event -> remove(this));

            Div top = new Div(number, title, type, minutes, up, down, delete);
            top.addClassName("studio-steps__top");
            layout.add(top, description);
        }

        TeacherLessonPlanStepDto toDto() {
            return TeacherLessonPlanStepDto.builder()
                    .title(title.getValue() == null ? null : title.getValue().trim())
                    .activityType(type.getValue())
                    .minutes(minutes.getValue())
                    .description(description.getValue())
                    .build();
        }

        private static Button iconButton(VaadinIcon icon, String labelKey) {
            Button button = new Button(icon.create());
            button.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
            button.setTooltipText(I18n.t(labelKey));
            button.getElement().setAttribute("aria-label", I18n.t(labelKey));
            return button;
        }
    }
}
