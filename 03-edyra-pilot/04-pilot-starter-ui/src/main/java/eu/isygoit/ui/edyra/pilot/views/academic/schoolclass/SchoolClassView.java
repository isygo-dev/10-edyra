package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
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
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.CreateSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.DeleteSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.SchoolClassDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.UpdateSchoolClassDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Gestion des classes.
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/school-classes", layout = EdyraPilotMainLayout.class)
@PermitAll
public class SchoolClassView extends ManagementVerticalView implements HasDynamicTitle {

    private final SchoolClassServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolYearServiceApi yearService;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createButton = new Button(I18n.t("school.class.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));

    // ─── Filter state ──────────────────────────────────────────────
    private String selectedLevel;
    private String selectedYear;
    private IEnumClassStatus.Types selectedStatus;

    // ─── Data ──────────────────────────────────────────────────────
    private List<SchoolClassMinDto> allClasses = new ArrayList<>();
    private List<SchoolClassMinDto> currentClasses = new ArrayList<>();

    @Autowired
    public SchoolClassView(SchoolClassServiceApi service,
                           SchoolLevelServiceApi levelService,
                           SchoolYearServiceApi yearService) {
        this.service = service;
        this.levelService = levelService;
        this.yearService = yearService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("school-class-view");

        // ─── Header ─────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("school.class.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("school.class.view.subtitle"));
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

        loadClasses();
    }

    private HorizontalLayout buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("school.class.view.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterClasses());

        createButton.addClassName("toolbar-add-btn");
        createButton.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);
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

    static String levelDisplayName(SchoolClassMinDto c) {
        return c.getSchoolLevel() != null ? c.getSchoolLevel() : "-";
    }

    static String yearDisplayName(SchoolClassMinDto c) {
        return c.getSchoolYear() != null ? c.getSchoolYear() : "-";
    }

    private void filterClasses() {
        String search = searchField.getValue();

        currentClasses = allClasses.stream()
                .filter(c -> matchesSearch(c, search))
                .filter(c -> selectedLevel == null || selectedLevel.equals(levelDisplayName(c)))
                .filter(c -> selectedYear == null || selectedYear.equals(yearDisplayName(c)))
                .filter(c -> selectedStatus == null || c.getStatus() == selectedStatus)
                .collect(Collectors.toList());

        renderCards();
    }

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::loadClasses);

        var levelCombo = bar.addObjectFilter("school.class.view.filter.level",
                "common.filter.all",
                (String s) -> s,
                v -> {
                    selectedLevel = v;
                    filterClasses();
                });

        var yearCombo = bar.addObjectFilter("school.class.view.filter.school.year",
                "common.filter.all",
                (String s) -> s,
                v -> {
                    selectedYear = v;
                    filterClasses();
                });

        bar.addEnumFilter("common.filter.status",
                IEnumClassStatus.Types.values(),
                s -> I18n.t("school.class.status." + s.name()),
                v -> {
                    selectedStatus = v;
                    filterClasses();
                });

        // Dynamic population
        try {
            List<SchoolLevelMinDto> levels = levelService.findAllList().getBody();
            if (levels != null) {
                levelCombo.setItems(levels.stream().map(SchoolLevelMinDto::getName).filter(Objects::nonNull).distinct().collect(Collectors.toList()));
            }
            List<SchoolYearMinDto> years = yearService.findAllList().getBody();
            if (years != null) {
                yearCombo.setItems(years.stream().map(SchoolYearMinDto::getName).filter(Objects::nonNull).distinct().collect(Collectors.toList()));
            }
        } catch (Exception e) {
            log.warn("Could not load filter choices", e);
        }

        return bar;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    public void loadClasses() {
        showLoading(true);
        try {
            var response = service.findAllList();
            allClasses = response.getBody() != null ? response.getBody() : new ArrayList<>();
            filterClasses();
        } catch (Exception e) {
            log.error("Erreur chargement classes", e);
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private boolean matchesSearch(SchoolClassMinDto c, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(c.getName(), lower)
                || contains(levelDisplayName(c), lower)
                || contains(c.getSection(), lower)
                || contains(c.getCode(), lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentClasses.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (SchoolClassMinDto dto : currentClasses) {
            cardsContainer.add(new SchoolClassCard(this, dto, this::loadClasses));
        }
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.INSTITUTION.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("school.class.view.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("school.class.view.empty.description"));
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
        new CreateSchoolClassDialog(this, service, levelService, yearService, this::loadClasses).open();
    }

    public void deleteClass(SchoolClassMinDto dto) {
        new DeleteSchoolClassDialog(this, service, dto, this::loadClasses).open();
    }

    public void archiveClass(SchoolClassMinDto dto) {
        changeStatusAndReload(dto, IEnumClassStatus.Types.ARCHIVED, I18n.t("school.class.archive.success", dto.getName()));
    }

    public void restoreClass(SchoolClassMinDto dto) {
        changeStatusAndReload(dto, IEnumClassStatus.Types.ACTIVE, I18n.t("school.class.restore.success", dto.getName()));
    }

    private void changeStatusAndReload(SchoolClassMinDto dto, IEnumClassStatus.Types newStatus, String successMsg) {
        showLoading(true);
        try {
            SchoolClassDto full = fetchFull(dto);
            full.setStatus(newStatus);
            service.update(full.getId(), full);
            loadClasses();
            Notification.show(successMsg, 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    public void duplicateClass(SchoolClassMinDto dto) {
        showLoading(true);
        try {
            SchoolClassDto copy = SchoolClassDto.builder()
                    .code(buildDuplicatedCode(dto.getCode()))
                    .name((dto.getName() != null ? dto.getName() : "") + " (copie)")
                    .section(dto.getSection())
                    .maxStudents(dto.getMaxStudents())
                    .schoolLevel(dto.getSchoolLevel())
                    .schoolYear(dto.getSchoolYear())
                    .status(IEnumClassStatus.Types.ACTIVE)
                    .studentCount(0)
                    .build();

            service.create(copy);
            loadClasses();
            Notification.show(I18n.t("school.class.duplicate.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private String buildDuplicatedCode(String original) {
        String base = (original != null && !original.isBlank()) ? original : "CLS";
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return base + "-" + suffix;
    }

    public void openDetailsDialog(SchoolClassMinDto dto) {
        new SchoolClassDetailsViewDialog(fetchFull(dto)).open();
    }

    public void updateClass(SchoolClassMinDto dto) {
        new UpdateSchoolClassDialog(this, service, levelService, yearService, fetchFull(dto), this::loadClasses).open();
    }

    public void openUpdateDialog(SchoolClassMinDto dto) {
        updateClass(dto);
    }

    private SchoolClassDto fetchFull(SchoolClassMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load school class {} details", dto.getId(), e);
        }
        return SchoolClassDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .section(dto.getSection())
                .maxStudents(dto.getMaxStudents())
                .status(dto.getStatus())
                .schoolLevel(dto.getSchoolLevel())
                .schoolYear(dto.getSchoolYear())
                .studentCount(dto.getStudentCount())
                .build();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("school.class.view.title");
    }
}