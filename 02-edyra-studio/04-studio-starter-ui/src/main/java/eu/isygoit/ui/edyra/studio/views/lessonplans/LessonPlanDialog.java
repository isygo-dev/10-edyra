package eu.isygoit.ui.edyra.studio.views.lessonplans;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.TeacherLessonPlanDto;
import eu.isygoit.edyra.feign.studio.TeacherLessonPlanFeignService;
import eu.isygoit.enums.IEnumLessonPlanStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioActionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioCalls;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog.SubjectRef;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Create or edit a lesson plan. The stored version travels with the form: if someone else saved the plan in the
 * meantime the save is refused with a clear message instead of overwriting their work.
 */
class LessonPlanDialog extends StudioActionDialog {

    private final TeacherLessonPlanFeignService service;
    private final TeacherLessonPlanDto existing;
    private final TextField title = new TextField(I18n.t("edyra.studio.plans.field.title"));
    private final ComboBox<SubjectRef> subject = new ComboBox<>(I18n.t("edyra.studio.plans.field.subject"));
    private final IntegerField duration = new IntegerField(I18n.t("edyra.studio.plans.field.duration"));
    private final TextArea objectives = new TextArea(I18n.t("edyra.studio.plans.field.objectives"));
    private final TextArea sequence = new TextArea(I18n.t("edyra.studio.plans.field.sequence"));
    private final TextArea materials = new TextArea(I18n.t("edyra.studio.plans.field.materials"));
    private final TextArea differentiation = new TextArea(I18n.t("edyra.studio.plans.field.differentiation"));
    private final LessonPlanStepsEditor steps = new LessonPlanStepsEditor();
    private final Checkbox ready = new Checkbox(I18n.t("edyra.studio.plans.field.ready"));

    LessonPlanDialog(TeacherLessonPlanFeignService service, TeacherTeachingCatalog catalog,
                     TeacherLessonPlanDto existing, Runnable onSaved) {
        super(I18n.t(existing == null ? "edyra.studio.plans.dialog.create" : "edyra.studio.plans.dialog.edit"),
                onSaved);
        this.service = service;
        this.existing = existing;
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);

        title.setRequired(true);
        title.setMaxLength(100);
        title.setWidthFull();
        subject.setItemLabelGenerator(SubjectRef::toString);
        subject.setClearButtonVisible(true);
        subject.setItems(subjects(catalog));
        subject.setHelperText(I18n.t("edyra.studio.plans.field.subject.help"));
        duration.setMin(1);
        duration.setMax(600);
        duration.setStepButtonsVisible(true);
        duration.setSuffixComponent(new com.vaadin.flow.component.html.Span(I18n.t("edyra.studio.plans.minutes.unit")));
        area(objectives, 2000, 3);
        area(sequence, 4000, 3);
        duration.addValueChangeListener(event -> steps.setTargetMinutes(event.getValue()));
        area(materials, 1000, 2);
        area(differentiation, 1000, 2);
        ready.setHelperText(I18n.t("edyra.studio.plans.field.ready.help"));

        if (existing != null) {
            title.setValue(nz(existing.getTitle()));
            if (StringUtils.hasText(existing.getSubjectCode())) {
                subject.setValue(new SubjectRef(existing.getSubjectCode(), existing.getSubjectName(), List.of()));
            }
            duration.setValue(existing.getDurationMinutes());
            objectives.setValue(nz(existing.getObjectives()));
            sequence.setValue(nz(existing.getSequence()));
            steps.setSteps(existing.getSteps());
            steps.setTargetMinutes(existing.getDurationMinutes());
            materials.setValue(nz(existing.getMaterials()));
            differentiation.setValue(nz(existing.getDifferentiation()));
            ready.setValue(existing.getStatus() == IEnumLessonPlanStatus.Types.READY);
        }

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(title, subject, duration, objectives, steps, sequence, materials, differentiation, ready);
        form.setColspan(title, 2);
        form.setColspan(objectives, 2);
        form.setColspan(steps, 2);
        form.setColspan(sequence, 2);
        form.setColspan(materials, 2);
        form.setColspan(differentiation, 2);
        form.setColspan(ready, 2);
        addContent(form);
    }

    private List<SubjectRef> subjects(TeacherTeachingCatalog catalog) {
        List<SubjectRef> items = new ArrayList<>();
        try {
            items.addAll(catalog.subjects());
        } catch (RuntimeException failure) {
            subject.setHelperText(I18n.t("edyra.studio.plans.field.subject.unavailable"));
        }
        if (existing != null && StringUtils.hasText(existing.getSubjectCode())
                && items.stream().noneMatch(s -> existing.getSubjectCode().equals(s.code()))) {
            items.add(new SubjectRef(existing.getSubjectCode(), existing.getSubjectName(), List.of()));
        }
        return items;
    }

    private static void area(TextArea area, int max, int rows) {
        area.setMaxLength(max);
        area.setWidthFull();
        area.setMinHeight(rows * 1.6 + "rem");
        area.setValueChangeMode(com.vaadin.flow.data.value.ValueChangeMode.EAGER);
        area.setHelperText("0 / " + max);
        area.addValueChangeListener(event -> area.setHelperText(event.getValue().length() + " / " + max));
    }

    private static String nz(String value) {
        return value == null ? "" : value;
    }

    @Override
    protected boolean onOk() {
        if (title.isEmpty()) {
            title.setInvalid(true);
            title.setErrorMessage(I18n.t("edyra.studio.field.required"));
            append(I18n.t("edyra.studio.field.required"));
            return false;
        }
        if (duration.getValue() != null && (duration.getValue() < 1 || duration.getValue() > 600)) {
            append(I18n.t("edyra.studio.plans.field.duration.range"));
            return false;
        }
        if (steps.hasInvalidStep()) {
            append(I18n.t("edyra.studio.plans.steps.title.required"));
            return false;
        }
        SubjectRef chosen = subject.getValue();
        TeacherLessonPlanDto request = TeacherLessonPlanDto.builder()
                .title(title.getValue())
                .subjectCode(chosen == null ? null : chosen.code())
                .subjectName(chosen == null ? null : chosen.toString())
                .durationMinutes(duration.getValue())
                .objectives(objectives.getValue())
                .sequence(sequence.getValue())
                .steps(steps.getSteps())
                .materials(materials.getValue())
                .differentiation(differentiation.getValue())
                .status(ready.getValue() ? IEnumLessonPlanStatus.Types.READY : IEnumLessonPlanStatus.Types.DRAFT)
                .build();
        try {
            if (existing == null) {
                StudioCalls.body(service.createMyPlan(request));
            } else {
                request.setVersion(existing.getVersion());
                StudioCalls.body(service.updateMyPlan(existing.getId(), request));
            }
            append(I18n.t("edyra.studio.plans.saved"));
            return true;
        } catch (RuntimeException failure) {
            append(StudioCalls.userMessage(failure));
            return false;
        }
    }
}
