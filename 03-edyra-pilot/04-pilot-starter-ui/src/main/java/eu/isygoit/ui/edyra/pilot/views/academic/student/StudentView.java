package eu.isygoit.ui.edyra.pilot.views.academic.student;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.CreateStudentDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.DeleteStudentDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.StudentDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.UpdateStudentDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Gestion des étudiants.
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/students", layout = EdyraPilotMainLayout.class)
@PermitAll
public class StudentView extends ManagementVerticalView implements HasDynamicTitle {

    private final StudentFacadeServiceApi service;
    private final ParentFacadeServiceApi parentService;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createButton = new Button(I18n.t("student.view.create.button"),
            new Icon(VaadinIcon.PLUS_CIRCLE));

    // ─── Filter state ──────────────────────────────────────────────
    // ─── Data ──────────────────────────────────────────────────────
    private List<StudentMinDto> allStudents = new ArrayList<>();
    private List<StudentMinDto> currentStudents = new ArrayList<>();

    @Autowired
    public StudentView(StudentFacadeServiceApi service,
                       ParentFacadeServiceApi parentService,
                       SchoolLevelServiceApi levelService,
                       SchoolClassServiceApi classService) {
        this.service = service;
        this.parentService = parentService;
        this.levelService = levelService;
        this.classService = classService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("student-view");

        // ─── Header ─────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("student.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("student.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ────────────────────────────────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());
        panel.add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        loadStudents();
    }

    private HorizontalLayout buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("student.view.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterStudents());

        createButton.addClassName("toolbar-add-btn");
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createButton.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, createButton);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::loadStudents);
        return bar;
    }

    public void loadStudents() {
        showLoading(true);
        try {
            var response = service.findAllList();
            allStudents = response.getBody() != null ? response.getBody() : new ArrayList<>();
            filterStudents();
        } catch (Exception e) {
            log.error("Erreur chargement étudiants", e);
            Notification.show(I18n.t("student.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void filterStudents() {
        String search = searchField.getValue();

        currentStudents = allStudents.stream()
                .filter(s -> matchesSearch(s, search))
                .collect(Collectors.toList());

        renderCards();
    }

    private boolean matchesSearch(StudentMinDto s, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(s.getFirstName(), lower)
                || contains(s.getLastName(), lower)
                || contains(s.getEmail(), lower)
                || contains(s.getPhone(), lower)
                || contains(s.getCode(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentStudents.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (StudentMinDto dto : currentStudents) {
            cardsContainer.add(new StudentCard(this, dto, service, this::loadStudents));
        }
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.USER.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("student.view.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("student.view.empty.description"));
        description.addClassName("panel__empty__description");

        empty.add(iconWrap, title, description);
        return empty;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        createButton.setEnabled(!show);
    }

    private void openCreateDialog() {
        new CreateStudentDialog(this, service, parentService, levelService, classService, this::loadStudents).open();
    }

    public void deleteStudent(StudentMinDto dto) {
        new DeleteStudentDialog(this, service, dto, this::loadStudents).open();
    }

    public void openDetailsDialog(StudentMinDto dto) {
        new StudentDetailsViewDialog(fetchFull(dto), service).open();
    }

    public void openUpdateDialog(StudentMinDto dto) {
        new UpdateStudentDialog(this, service, parentService, levelService, classService, fetchFull(dto), this::loadStudents).open();
    }

    private StudentDto fetchFull(StudentMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load student {} details", dto.getId(), e);
        }
        return StudentDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .status(dto.getStatus())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .imagePath(dto.getImagePath())
                .originalFileName(dto.getOriginalFileName())
                .build();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("student.view.title");
    }
}