package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.dialog.DialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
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
    private final Div requestsEmpty = new Div();
    private VerticalLayout previewPanel;

    public TeacherAbsenceRequestView(TeacherAbsenceServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        buildView();
        loadMine();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("teacher.absence.title");
    }

    private void buildView() {
        dateFrom.setValue(LocalDate.now());
        dateUntil.setValue(LocalDate.now());
        category.setItems(IEnumTeacherAbsenceCategory.Types.values());
        category.setItemLabelGenerator(this::categoryLabel);
        category.setRequired(true);
        note.setMaxLength(500);
        note.setHelperText(I18n.t("teacher.absence.note.hint"));
        coverWork.setMaxLength(2000);
        coverWork.setHelperText(I18n.t("teacher.absence.cover-work.hint"));

        Button previewButton = new Button(I18n.t("teacher.absence.preview"), VaadinIcon.EYE.create(),
                event -> loadPreview());
        Button submitButton = new Button(I18n.t("teacher.absence.submit"), VaadinIcon.PAPERPLANE.create(),
                event -> submit());
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout actions = new HorizontalLayout(previewButton, submitButton);
        actions.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        actions.setWidthFull();

        FormLayout fields = DialogLayout.responsiveForm();
        fields.add(dateFrom, dateUntil, category);
        fields.add(note, 3);
        fields.add(coverWork, 3);

        previewGrid.addColumn(item -> LocaleAwareDateFormat.format(item.getDate()))
                .setHeader(I18n.t("teacher.absence.lesson.date")).setAutoWidth(true);
        previewGrid.addColumn(item -> item.getLesson().getStartTime())
                .setHeader(I18n.t("teacher.absence.lesson.time")).setAutoWidth(true);
        previewGrid.addColumn(item -> item.getLesson().getClassName())
                .setHeader(I18n.t("teacher.absence.lesson.class")).setAutoWidth(true);
        previewGrid.addColumn(item -> item.getLesson().getSubjectName())
                .setHeader(I18n.t("teacher.absence.lesson.subject")).setAutoWidth(true);
        styleGrid(previewGrid);
        previewGrid.setVisible(false);
        previewSummary.addClassName("panel__empty__description");

        requestGrid.addColumn(item -> LocaleAwareDateFormat.format(item.getDateFrom()) + " – "
                        + LocaleAwareDateFormat.format(item.getDateUntil()))
                .setHeader(I18n.t("teacher.absence.dates")).setAutoWidth(true);
        requestGrid.addColumn(item -> categoryLabel(item.getCategory()))
                .setHeader(I18n.t("teacher.absence.category")).setAutoWidth(true);
        requestGrid.addComponentColumn(item -> item.getStatus() == null ? new Span()
                        : PilotEnumTag.of(item.getStatus(), "teacher.absence.status"))
                .setHeader(I18n.t("teacher.absence.status")).setAutoWidth(true).setFlexGrow(0);
        requestGrid.addColumn(item -> item.getAffectedLessons() == null ? 0 : item.getAffectedLessons().size())
                .setHeader(I18n.t("teacher.absence.affected-count")).setAutoWidth(true);
        PilotGridColumns.actionsColumn(requestGrid, List.of(
                PilotGridColumns.RowAction.<TeacherAbsenceRequestDto>danger(VaadinIcon.CLOSE_CIRCLE,
                                I18n.t("teacher.absence.cancel"), this::cancel)
                        .when(item -> item.getStatus() == IEnumTeacherAbsenceStatus.Types.PENDING_APPROVAL)));
        styleGrid(requestGrid);

        requestsEmpty.addClassName("panel__empty");
        requestsEmpty.add(new H4(I18n.t("teacher.absence.my-requests.empty.title")),
                new Paragraph(I18n.t("teacher.absence.my-requests.empty.message")));
        requestsEmpty.setVisible(false);

        previewPanel = panel("teacher.absence.preview", VaadinIcon.EYE, previewSummary, previewGrid);
        previewPanel.setVisible(false);
        add(new PageHeader("teacher.absence.title", "teacher.absence.subtitle"),
                panel("teacher.absence.new-request", VaadinIcon.CALENDAR_USER, fields, actions),
                previewPanel,
                panel("teacher.absence.my-requests", VaadinIcon.LIST, requestsEmpty, requestGrid));
    }

    /**
     * A card of the page, like the panels of the list pages, with a section title.
     */
    private static VerticalLayout panel(String titleKey, VaadinIcon icon, Component... content) {
        H3 title = new H3(icon.create(), new Span(I18n.t(titleKey)));
        title.addClassName("wams-section-title");
        VerticalLayout panel = new VerticalLayout(title);
        panel.add(content);
        panel.setPadding(false);
        panel.setSpacing(true);
        panel.setWidthFull();
        panel.addClassName("admin-panel");
        return panel;
    }

    private static void styleGrid(Grid<?> grid) {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setAllRowsVisible(true);
        grid.setWidthFull();
        grid.addClassName("management-grid");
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
            previewPanel.setVisible(true);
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
            List<TeacherAbsenceRequestDto> mine = response.getBody() == null ? List.of() : response.getBody();
            requestGrid.setItems(mine);
            requestGrid.setVisible(!mine.isEmpty());
            requestsEmpty.setVisible(mine.isEmpty());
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
