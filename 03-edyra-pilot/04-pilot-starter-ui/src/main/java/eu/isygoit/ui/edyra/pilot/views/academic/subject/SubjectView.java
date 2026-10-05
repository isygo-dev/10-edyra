package eu.isygoit.ui.edyra.pilot.views.academic.subject;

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
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.enums.IEnumSubjectCategory;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.CreateSubjectDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.DeleteSubjectDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.SubjectDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.UpdateSubjectDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * EDYRA PILOT — Gestion des matières.
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/subjects", layout = EdyraPilotMainLayout.class)
@PermitAll
public class SubjectView extends ManagementVerticalView implements HasDynamicTitle {

    public static final List<IEnumSubjectCategory.Types> AVAILABLE_CATEGORIES =
            List.of(IEnumSubjectCategory.Types.values());

    private final SubjectServiceApi service;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createButton = new Button(I18n.t("subject.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));

    // ─── Filter state ──────────────────────────────────────────────
    private IEnumSubjectCategory.Types selectedCategory;
    private IEnumSubjectStatus.Types selectedStatus;

    // ─── Data ──────────────────────────────────────────────────────
    private List<SubjectMinDto> allSubjects = new ArrayList<>();
    private List<SubjectMinDto> currentSubjects = new ArrayList<>();

    @Autowired
    public SubjectView(SubjectServiceApi service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("subject-view");

        // ─── Header ─────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("subject.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("subject.view.subtitle"));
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

        loadSubjects();
    }

    private HorizontalLayout buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("subject.view.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterSubjects());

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

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::loadSubjects);

        bar.addEnumFilter("subject.view.filter.category",
                IEnumSubjectCategory.Types.values(),
                SubjectCategoryLabels::label,
                v -> {
                    selectedCategory = v;
                    filterSubjects();
                });

        bar.addEnumFilter("common.filter.status",
                IEnumSubjectStatus.Types.values(),
                s -> I18n.t("subject.status." + s.name()),
                v -> {
                    selectedStatus = v;
                    filterSubjects();
                });

        return bar;
    }

    public void loadSubjects() {
        showLoading(true);
        try {
            var response = service.findAllList();
            allSubjects = response.getBody() != null ? response.getBody() : new ArrayList<>();
            filterSubjects();
        } catch (Exception e) {
            log.error("Erreur chargement matières", e);
            Notification.show(I18n.t("subject.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void filterSubjects() {
        String search = searchField.getValue();

        currentSubjects = allSubjects.stream()
                .filter(s -> matchesSearch(s, search))
                .filter(s -> selectedCategory == null || selectedCategory == s.getCategory())
                .filter(s -> selectedStatus == null || s.getStatus() == selectedStatus)
                .collect(Collectors.toList());

        renderCards();
    }

    private boolean matchesSearch(SubjectMinDto s, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(s.getName(), lower)
                || contains(s.getCode(), lower)
                || (s.getCategory() != null
                && (contains(s.getCategory().name(), lower)
                || contains(s.getCategory().meaning(), lower)
                || contains(SubjectCategoryLabels.label(s.getCategory()), lower)));
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentSubjects.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (SubjectMinDto dto : currentSubjects) {
            cardsContainer.add(new SubjectCard(this, dto, this::loadSubjects));
        }
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.BOOK.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("subject.view.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("subject.view.empty.description"));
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
        new CreateSubjectDialog(this, service, this::loadSubjects).open();
    }

    public void deleteSubject(SubjectMinDto dto) {
        new DeleteSubjectDialog(this, service, dto, this::loadSubjects).open();
    }

    public void archiveSubject(SubjectMinDto dto) {
        showLoading(true);
        try {
            SubjectDto full = fetchFull(dto);
            full.setStatus(IEnumSubjectStatus.Types.ARCHIVED);
            service.update(full.getId(), full);
            loadSubjects();
            Notification.show(I18n.t("subject.archive.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("subject.archive.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    public void duplicateSubject(SubjectMinDto dto) {
        showLoading(true);
        try {
            SubjectDto copy = SubjectDto.builder()
                    .code(buildDuplicatedCode(dto.getCode()))
                    .name(dto.getName() != null ? dto.getName() + " (copie)" : "Copie")
                    .category(dto.getCategory())
                    .coefficient(dto.getCoefficient())
                    .status(IEnumSubjectStatus.Types.ACTIVE)
                    .build();

            service.create(copy);
            loadSubjects();
            Notification.show(I18n.t("subject.duplicate.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("subject.duplicate.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private String buildDuplicatedCode(String original) {
        String base = (original != null && !original.isBlank()) ? original : "SUB";
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return base + "-" + suffix;
    }

    public void openDetailsDialog(SubjectMinDto dto) {
        new SubjectDetailsViewDialog(fetchFull(dto)).open();
    }

    public void updateSubject(SubjectMinDto dto) {
        new UpdateSubjectDialog(this, service, fetchFull(dto), this::loadSubjects).open();
    }

    public void openUpdateDialog(SubjectMinDto dto) {
        updateSubject(dto);
    }

    private SubjectDto fetchFull(SubjectMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load subject {} details", dto.getId(), e);
        }
        return SubjectDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .coefficient(dto.getCoefficient())
                .category(dto.getCategory())
                .status(dto.getStatus())
                .build();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("subject.view.title");
    }
}