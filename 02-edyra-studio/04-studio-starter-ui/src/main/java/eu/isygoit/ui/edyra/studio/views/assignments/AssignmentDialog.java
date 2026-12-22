package eu.isygoit.ui.edyra.studio.views.assignments;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.TeacherAssignmentDto;
import eu.isygoit.edyra.feign.studio.TeacherAssignmentFeignService;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumAssignmentType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioActionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioCalls;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog.ClassRef;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog.SubjectRef;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Create or edit homework. A draft is private; ticking "publish" makes it visible to the class. Once published the
 * class is fixed, and changing the due date keeps the previous one on the record.
 */
class AssignmentDialog extends StudioActionDialog {

    private final TeacherAssignmentFeignService service;
    private final TextField title = new TextField(I18n.t("edyra.studio.assignments.field.title"));
    private final ComboBox<IEnumAssignmentType.Types> type =
            new ComboBox<>(I18n.t("edyra.studio.assignments.field.type"));
    private final ComboBox<ClassRef> schoolClass = new ComboBox<>(I18n.t("edyra.studio.assignments.field.class"));
    private final ComboBox<SubjectRef> subject = new ComboBox<>(I18n.t("edyra.studio.assignments.field.subject"));
    private final TextArea instructions = new TextArea(I18n.t("edyra.studio.assignments.field.instructions"));
    private final DateTimePicker due = new DateTimePicker(I18n.t("edyra.studio.assignments.field.due"));
    private final IntegerField minutes = new IntegerField(I18n.t("edyra.studio.assignments.field.minutes"));
    private final Checkbox publish = new Checkbox(I18n.t("edyra.studio.assignments.field.publish"));
    /**
     * The stored assignment; replaced by the saved one so a retry after a failed publish sends the right version.
     */
    private TeacherAssignmentDto existing;

    AssignmentDialog(TeacherAssignmentFeignService service, TeacherTeachingCatalog catalog,
                     TeacherAssignmentDto existing, Runnable onSaved) {
        super(I18n.t(existing == null ? "edyra.studio.assignments.dialog.create"
                : "edyra.studio.assignments.dialog.edit"), onSaved);
        this.service = service;
        this.existing = existing;
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);
        boolean published = existing != null && existing.getStatus() == IEnumAssignmentStatus.Types.PUBLISHED;

        title.setRequired(true);
        title.setMaxLength(100);
        title.setWidthFull();
        type.setItems(IEnumAssignmentType.Types.values());
        type.setItemLabelGenerator(value -> I18n.t("edyra.studio.assignment.type." + value.name()));
        type.setValue(IEnumAssignmentType.Types.EXERCISE);
        type.setAllowCustomValue(false);

        schoolClass.setRequired(true);
        schoolClass.setItemLabelGenerator(ClassRef::toString);
        subject.setItemLabelGenerator(SubjectRef::toString);
        subject.setClearButtonVisible(true);
        loadChoices(catalog);
        schoolClass.setEnabled(!published);
        if (published) {
            schoolClass.setHelperText(I18n.t("edyra.studio.assignments.field.class.locked"));
        }

        instructions.setMaxLength(4000);
        instructions.setWidthFull();
        instructions.setMinHeight("8rem");
        instructions.setValueChangeMode(com.vaadin.flow.data.value.ValueChangeMode.EAGER);
        instructions.setHelperText("0 / 4000");
        instructions.addValueChangeListener(event -> instructions.setHelperText(event.getValue().length() + " / 4000"));

        due.setStep(java.time.Duration.ofMinutes(15));
        minutes.setMin(1);
        minutes.setMax(1440);
        minutes.setStepButtonsVisible(true);
        minutes.setSuffixComponent(new Span(I18n.t("edyra.studio.plans.minutes.unit")));

        publish.setHelperText(I18n.t("edyra.studio.assignments.field.publish.help"));
        publish.setVisible(!published);

        if (existing != null) {
            title.setValue(existing.getTitle() == null ? "" : existing.getTitle());
            type.setValue(existing.getType() == null ? IEnumAssignmentType.Types.EXERCISE : existing.getType());
            instructions.setValue(existing.getInstructions() == null ? "" : existing.getInstructions());
            due.setValue(existing.getDueDate());
            minutes.setValue(existing.getEstimatedMinutes());
        } else {
            due.setValue(LocalDateTime.now().plusDays(7).withHour(8).withMinute(0).withSecond(0).withNano(0));
        }

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(title, type, schoolClass, subject, instructions, due, minutes, publish);
        form.setColspan(title, 2);
        form.setColspan(instructions, 2);
        form.setColspan(publish, 2);
        addContent(form);
    }

    private void loadChoices(TeacherTeachingCatalog catalog) {
        List<ClassRef> classes = new ArrayList<>();
        List<SubjectRef> subjects = new ArrayList<>();
        try {
            classes.addAll(catalog.classes());
            subjects.addAll(catalog.subjects());
        } catch (RuntimeException failure) {
            schoolClass.setHelperText(I18n.t("edyra.studio.assignments.field.class.unavailable"));
        }
        if (existing != null) {
            if (StringUtils.hasText(existing.getClassCode())
                    && classes.stream().noneMatch(c -> existing.getClassCode().equals(c.code()))) {
                classes.add(new ClassRef(existing.getClassCode(), existing.getClassName()));
            }
            if (StringUtils.hasText(existing.getSubjectCode())
                    && subjects.stream().noneMatch(s -> existing.getSubjectCode().equals(s.code()))) {
                subjects.add(new SubjectRef(existing.getSubjectCode(), existing.getSubjectName(), List.of()));
            }
        }
        schoolClass.setItems(classes);
        subject.setItems(subjects);
        if (existing != null) {
            classes.stream().filter(c -> c.code().equals(existing.getClassCode())).findFirst()
                    .ifPresent(schoolClass::setValue);
            subjects.stream().filter(s -> s.code().equals(existing.getSubjectCode())).findFirst()
                    .ifPresent(subject::setValue);
        }
    }

    @Override
    protected boolean onOk() {
        if (title.isEmpty()) {
            title.setInvalid(true);
            title.setErrorMessage(I18n.t("edyra.studio.field.required"));
            append(I18n.t("edyra.studio.field.required"));
            return false;
        }
        if (schoolClass.getValue() == null) {
            schoolClass.setInvalid(true);
            schoolClass.setErrorMessage(I18n.t("edyra.studio.field.required"));
            append(I18n.t("edyra.studio.assignments.class.required"));
            return false;
        }
        boolean wantsPublish = publish.isVisible() && publish.getValue();
        boolean published = existing != null && existing.getStatus() == IEnumAssignmentStatus.Types.PUBLISHED;
        if ((wantsPublish || published) && due.getValue() == null) {
            due.setInvalid(true);
            due.setErrorMessage(I18n.t("edyra.studio.assignments.due.required"));
            append(I18n.t("edyra.studio.assignments.due.required"));
            return false;
        }
        SubjectRef chosenSubject = subject.getValue();
        TeacherAssignmentDto request = TeacherAssignmentDto.builder()
                .title(title.getValue())
                .type(type.getValue())
                .classCode(schoolClass.getValue().code())
                .subjectCode(chosenSubject == null ? null : chosenSubject.code())
                .subjectName(chosenSubject == null ? null : chosenSubject.toString())
                .instructions(instructions.getValue())
                .dueDate(due.getValue())
                .estimatedMinutes(minutes.getValue())
                .deliveryId(existing == null ? null : existing.getDeliveryId())
                .version(existing == null ? null : existing.getVersion())
                .build();
        try {
            TeacherAssignmentDto saved = existing == null
                    ? StudioCalls.body(service.createMyAssignment(request))
                    : StudioCalls.body(service.updateMyAssignment(existing.getId(), request));
            existing = saved;
            if (wantsPublish) {
                StudioCalls.body(service.publishMyAssignment(saved.getId()));
                append(I18n.t("edyra.studio.assignments.published"));
            } else {
                append(I18n.t("edyra.studio.assignments.saved"));
            }
            return true;
        } catch (RuntimeException failure) {
            append(StudioCalls.userMessage(failure));
            return false;
        }
    }
}
