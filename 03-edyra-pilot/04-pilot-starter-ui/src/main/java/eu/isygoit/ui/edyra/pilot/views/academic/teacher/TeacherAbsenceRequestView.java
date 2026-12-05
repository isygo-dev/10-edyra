package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherAbsenceServiceApi;
import eu.isygoit.dto.data.TeacherAbsenceLessonDto;
import eu.isygoit.dto.data.TeacherAbsencePreviewDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestCreateDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestDto;
import eu.isygoit.enums.IEnumTeacherAbsenceCategory;
import eu.isygoit.enums.IEnumTeacherAbsenceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/my-absences", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TeacherAbsenceRequestView extends ManagementVerticalView implements HasDynamicTitle {

    private final TeacherAbsenceServiceApi service;
    private final DatePicker dateFrom = new DatePicker(I18n.t("teacher.absence.from"));
    private final DatePicker dateUntil = new DatePicker(I18n.t("teacher.absence.until"));
    private final ComboBox<IEnumTeacherAbsenceCategory.Types> category = new ComboBox<>(
            I18n.t("teacher.absence.category"));
    private final TextArea note = new TextArea(I18n.t("teacher.absence.note"));
    private final TextArea coverWork = new TextArea(I18n.t("teacher.absence.cover-work"));
    private final Grid<TeacherAbsenceLessonDto> previewGrid = new Grid<>();
    private final Grid<TeacherAbsenceRequestDto> requestGrid = new Grid<>();
    private final Div previewSummary = new Div();

    public TeacherAbsenceRequestView(TeacherAbsenceServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        buildView();
        loadMine();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("teacher.absence.title");
    }

    private void buildView() {
        H2 title = new H2(I18n.t("teacher.absence.title"));
        Paragraph subtitle = new Paragraph(I18n.t("teacher.absence.subtitle"));
        Div header = new Div(title, subtitle);
        header.addClassNames("administration-header", "teacher-absence-header");

        dateFrom.setValue(LocalDate.now());
        dateUntil.setValue(LocalDate.now());
        category.setItems(IEnumTeacherAbsenceCategory.Types.values());
        category.setItemLabelGenerator(this::categoryLabel);
        category.setRequired(true);
        note.setMaxLength(500);
        note.setHelperText(I18n.t("teacher.absence.note.hint"));
        note.setWidthFull();
        coverWork.setMaxLength(2000);
        coverWork.setHelperText(I18n.t("teacher.absence.cover-work.hint"));
        coverWork.setWidthFull();

        Button previewButton = new Button(I18n.t("teacher.absence.preview"), event -> loadPreview());
        Button submitButton = new Button(I18n.t("teacher.absence.submit"), event -> submit());
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout dates = new HorizontalLayout(dateFrom, dateUntil, category);
        dates.setWidthFull();
        dates.setAlignItems(FlexComponent.Alignment.END);
        HorizontalLayout actions = new HorizontalLayout(previewButton, submitButton);

        VerticalLayout form = new VerticalLayout(dates, note, coverWork, actions);
        form.setPadding(false);
        form.setSpacing(true);
        form.addClassNames("timetable-panel", "teacher-absence-form");

        previewGrid.addColumn(TeacherAbsenceLessonDto::getDate)
                .setHeader(I18n.t("teacher.absence.lesson.date")).setAutoWidth(true);
        previewGrid.addColumn(item -> item.getLesson().getStartTime())
                .setHeader(I18n.t("teacher.absence.lesson.time")).setAutoWidth(true);
        previewGrid.addColumn(item -> item.getLesson().getClassName())
                .setHeader(I18n.t("teacher.absence.lesson.class")).setAutoWidth(true);
        previewGrid.addColumn(item -> item.getLesson().getSubjectName())
                .setHeader(I18n.t("teacher.absence.lesson.subject")).setAutoWidth(true);
        previewGrid.setAllRowsVisible(true);
        previewGrid.setVisible(false);
        previewGrid.addClassName("teacher-absence-lessons");

        previewSummary.addClassName("teacher-absence-preview-summary");
        VerticalLayout previewPanel = new VerticalLayout(previewSummary, previewGrid);
        previewPanel.setPadding(false);
        previewPanel.addClassNames("timetable-panel", "teacher-absence-preview");

        requestGrid.addColumn(item -> item.getDateFrom() + " – " + item.getDateUntil())
                .setHeader(I18n.t("teacher.absence.dates")).setAutoWidth(true);
        requestGrid.addColumn(item -> categoryLabel(item.getCategory()))
                .setHeader(I18n.t("teacher.absence.category")).setAutoWidth(true);
        requestGrid.addColumn(item -> I18n.t("teacher.absence.status." + item.getStatus().name()))
                .setHeader(I18n.t("teacher.absence.status")).setAutoWidth(true);
        requestGrid.addColumn(item -> item.getAffectedLessons() == null ? 0 : item.getAffectedLessons().size())
                .setHeader(I18n.t("teacher.absence.affected-count")).setAutoWidth(true);
        requestGrid.addComponentColumn(item -> {
            Button cancel = new Button(I18n.t("teacher.absence.cancel"));
            cancel.setVisible(item.getStatus() == IEnumTeacherAbsenceStatus.Types.PENDING_APPROVAL);
            cancel.addClickListener(event -> cancel(item));
            return cancel;
        }).setAutoWidth(true);
        requestGrid.setAllRowsVisible(true);
        requestGrid.addClassName("teacher-absence-requests");

        VerticalLayout requestPanel = new VerticalLayout(
                new H2(I18n.t("teacher.absence.my-requests")), requestGrid);
        requestPanel.setPadding(false);
        requestPanel.addClassNames("timetable-panel", "teacher-absence-requests-panel");
        add(header, form, previewPanel, requestPanel);
    }

    private void loadPreview() {
        try {
            ResponseEntity<TeacherAbsencePreviewDto> response =
                    service.preview(dateFrom.getValue(), dateUntil.getValue());
            TeacherAbsencePreviewDto preview = response.getBody();
            if (preview == null) {
                throw new IllegalStateException("Pilot returned an empty absence preview.");
            }
            List<TeacherAbsenceLessonDto> lessons = preview.getAffectedLessons() == null
                    ? List.of() : preview.getAffectedLessons();
            previewGrid.setItems(lessons);
            previewGrid.setVisible(!lessons.isEmpty());
            previewSummary.setText(I18n.t("teacher.absence.preview.count", lessons.size()));
        } catch (RuntimeException exception) {
            log.error("Unable to preview teacher absence request", exception);
            showError();
        }
    }

    private void submit() {
        if (dateFrom.isEmpty() || dateUntil.isEmpty() || category.isEmpty()) {
            showError();
            return;
        }
        try {
            ResponseEntity<TeacherAbsenceRequestDto> response = service.create(TeacherAbsenceRequestCreateDto.builder()
                    .dateFrom(dateFrom.getValue())
                    .dateUntil(dateUntil.getValue())
                    .category(category.getValue())
                    .note(note.getValue())
                    .coverWork(coverWork.getValue())
                    .build());
            if (response.getBody() == null) {
                throw new IllegalStateException("Pilot returned an empty absence request.");
            }
            notify(I18n.t("teacher.absence.submit.success"), false);
            loadMine();
            loadPreview();
        } catch (RuntimeException exception) {
            log.error("Unable to submit teacher absence request", exception);
            showError();
        }
    }

    private void loadMine() {
        try {
            ResponseEntity<List<TeacherAbsenceRequestDto>> response = service.mine();
            requestGrid.setItems(response.getBody() == null ? List.of() : response.getBody());
        } catch (RuntimeException exception) {
            log.error("Unable to load teacher absence requests", exception);
            showError();
        }
    }

    private void cancel(TeacherAbsenceRequestDto request) {
        try {
            service.cancel(request.getId());
            notify(I18n.t("teacher.absence.cancel.success"), false);
            loadMine();
        } catch (RuntimeException exception) {
            log.error("Unable to cancel teacher absence request {}", request.getId(), exception);
            showError();
        }
    }

    private void showError() {
        notify(I18n.t("teacher.absence.error"), true);
    }

    private void notify(String message, boolean error) {
        Notification notification = Notification.show(message, 4000, Notification.Position.BOTTOM_END);
        notification.addThemeVariants(error ? NotificationVariant.LUMO_ERROR : NotificationVariant.LUMO_SUCCESS);
    }

    private String categoryLabel(IEnumTeacherAbsenceCategory.Types value) {
        return value == null ? "" : I18n.t("teacher.absence.category." + value.name());
    }
}
