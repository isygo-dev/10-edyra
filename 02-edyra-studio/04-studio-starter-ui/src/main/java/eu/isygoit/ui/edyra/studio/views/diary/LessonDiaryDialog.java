package eu.isygoit.ui.edyra.studio.views.diary;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextArea;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonDeliveryDto;
import eu.isygoit.dto.data.TeacherLessonPlanDto;
import eu.isygoit.edyra.feign.studio.TeacherLessonDiaryFeignService;
import eu.isygoit.edyra.feign.studio.TeacherLessonPlanFeignService;
import eu.isygoit.enums.IEnumLessonDeliveryStatus;
import eu.isygoit.enums.IEnumObjectivesReached;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioActionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioCalls;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * Fill in or correct the diary entry of one lesson. The lesson (slot, date, class, subject) is fixed by PILOT's
 * timetable; the teacher says what was actually taught. Saving keeps a draft private; ticking "publish" makes it
 * visible to students and families. Editing a published entry keeps it published and records the edit.
 */
class LessonDiaryDialog extends StudioActionDialog {

    private final TeacherLessonDiaryFeignService service;
    private final Target target;
    private final ComboBox<TeacherLessonPlanDto> plan = new ComboBox<>(I18n.t("edyra.studio.diary.field.plan"));
    private final TextArea content = new TextArea(I18n.t("edyra.studio.diary.field.content"));
    private final ComboBox<IEnumObjectivesReached.Types> reached =
            new ComboBox<>(I18n.t("edyra.studio.diary.field.reached"));
    private final TextArea adaptations = new TextArea(I18n.t("edyra.studio.diary.field.adaptations"));
    private final TextArea resources = new TextArea(I18n.t("edyra.studio.diary.field.resources"));
    private final TextArea remarks = new TextArea(I18n.t("edyra.studio.diary.field.remarks"));
    private final Checkbox publish = new Checkbox(I18n.t("edyra.studio.diary.field.publish"));
    /**
     * The stored entry; replaced by the saved one so a retry after a failed publish sends the right version.
     */
    private TeacherLessonDeliveryDto existing;
    LessonDiaryDialog(TeacherLessonDiaryFeignService service, TeacherLessonPlanFeignService planService,
                      Target target, TeacherLessonDeliveryDto existing, Runnable onSaved) {
        super(I18n.t("edyra.studio.diary.dialog.title", target.label(), LocaleAwareDateFormat.format(target.date())),
                onSaved);
        this.service = service;
        this.target = target;
        this.existing = existing;
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);

        plan.setItemLabelGenerator(TeacherLessonPlanDto::getTitle);
        plan.setClearButtonVisible(true);
        loadPlans(planService);

        Button fromPlan = new Button(I18n.t("edyra.studio.diary.from-plan"), VaadinIcon.MAGIC.create(), event -> {
            TeacherLessonPlanDto chosen = plan.getValue();
            if (chosen != null && StringUtils.hasText(chosen.getObjectives()) && content.isEmpty()) {
                content.setValue(chosen.getObjectives());
            }
        });
        fromPlan.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_TERTIARY);
        fromPlan.setEnabled(false);
        plan.addValueChangeListener(event -> fromPlan.setEnabled(event.getValue() != null));

        reached.setItems(IEnumObjectivesReached.Types.values());
        reached.setItemLabelGenerator(value -> I18n.t("edyra.studio.diary.reached." + value.name()));
        reached.setClearButtonVisible(true);
        area(content, 4000, 6);
        content.setRequiredIndicatorVisible(true);
        area(adaptations, 1000, 2);
        area(resources, 1000, 2);
        area(remarks, 1000, 2);

        boolean published = existing != null && existing.getStatus() == IEnumLessonDeliveryStatus.Types.PUBLISHED;
        publish.setHelperText(I18n.t("edyra.studio.diary.field.publish.help"));
        publish.setVisible(!published);

        if (existing != null) {
            content.setValue(nz(existing.getContentCovered()));
            reached.setValue(existing.getObjectivesReached());
            adaptations.setValue(nz(existing.getAdaptations()));
            resources.setValue(nz(existing.getResources()));
            remarks.setValue(nz(existing.getRemarks()));
        }

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(plan, fromPlan, content, reached, adaptations, resources, remarks, publish);
        form.setColspan(content, 2);
        form.setColspan(adaptations, 2);
        form.setColspan(resources, 2);
        form.setColspan(remarks, 2);
        form.setColspan(publish, 2);
        if (published) {
            Span note = new Span(I18n.t("edyra.studio.diary.published-note"));
            note.addClassName("studio-detail-panel__subline");
            addContent(note, form);
        } else {
            addContent(form);
        }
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

    private void loadPlans(TeacherLessonPlanFeignService planService) {
        try {
            StudioPageDto<TeacherLessonPlanDto> page = StudioCalls.body(
                    planService.findMyPlans(null, "READY", target.subjectCode(), 0, 100));
            List<TeacherLessonPlanDto> plans = page.getContent() == null ? List.of() : page.getContent();
            plan.setItems(plans);
            plan.setHelperText(plans.isEmpty() ? I18n.t("edyra.studio.diary.field.plan.none") : null);
            plan.setEnabled(!plans.isEmpty());
            if (existing != null && existing.getPlanId() != null) {
                plans.stream().filter(p -> existing.getPlanId().equals(p.getId())).findFirst()
                        .ifPresent(plan::setValue);
            }
        } catch (RuntimeException failure) {
            plan.setEnabled(false);
            plan.setHelperText(I18n.t("edyra.studio.diary.field.plan.unavailable"));
        }
    }

    @Override
    protected boolean onOk() {
        boolean wantsPublish = publish.isVisible() && publish.getValue();
        boolean alreadyPublished = existing != null
                && existing.getStatus() == IEnumLessonDeliveryStatus.Types.PUBLISHED;
        if ((wantsPublish || alreadyPublished) && content.isEmpty()) {
            content.setInvalid(true);
            content.setErrorMessage(I18n.t("edyra.studio.diary.content.required"));
            append(I18n.t("edyra.studio.diary.content.required"));
            return false;
        }
        TeacherLessonDeliveryDto request = TeacherLessonDeliveryDto.builder()
                .planId(plan.getValue() == null ? null : plan.getValue().getId())
                .contentCovered(content.getValue())
                .objectivesReached(reached.getValue())
                .adaptations(adaptations.getValue())
                .resources(resources.getValue())
                .remarks(remarks.getValue())
                .version(existing == null ? null : existing.getVersion())
                .build();
        try {
            TeacherLessonDeliveryDto saved = StudioCalls.body(
                    service.saveMyEntry(target.slotId(), target.date(), request));
            existing = saved;
            if (wantsPublish) {
                StudioCalls.body(service.publishMyEntry(saved.getId()));
                append(I18n.t("edyra.studio.diary.published"));
            } else {
                append(I18n.t("edyra.studio.diary.saved"));
            }
            return true;
        } catch (RuntimeException failure) {
            append(StudioCalls.userMessage(failure));
            return false;
        }
    }

    /**
     * The lesson the entry is about.
     */
    record Target(Long slotId, LocalDate date, String subjectCode, String label) {
    }
}
