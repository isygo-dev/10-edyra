package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.CreateTeacherDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.DeleteTeacherDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.TeacherDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.UpdateTeacherDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/teachers", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des enseignants")
@PermitAll
public class TeacherView extends ManagementVerticalView {

    private final TeacherServiceApi service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("teacher.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final TextField searchField = new TextField();
    private final ComboBox<IEnumTeacherStatus.Types> statusFilter = new ComboBox<>();   // ✅ enum
    private final ProgressBar loadingBar = new ProgressBar();

    // Page/size pagination
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();

    private List<TeacherDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private int currentPage = 1;    // 1-based in the UI
    private int totalPages = 0;
    private long totalElements = 0;

    private String currentSearch = "";
    private IEnumTeacherStatus.Types currentStatus = null;

    @Autowired
    public TeacherView(TeacherServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("teacher.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        add(buildToolbar());

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        searchField.setPlaceholder(I18n.t("teacher.view.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue() != null ? e.getValue() : "";
            resetPaginationAndLoad();
        });

        statusFilter.setItems(IEnumTeacherStatus.Types.values());
        statusFilter.setItemLabelGenerator(s -> I18n.t("teacher.status." + s.name().toLowerCase()));
        statusFilter.setPlaceholder(I18n.t("teacher.view.filter.status"));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> {
            currentStatus = e.getValue();
            resetPaginationAndLoad();
        });

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        prevButton.addClickListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadPage();
            }
        });
        nextButton.addClickListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                loadPage();
            }
        });

        resetPaginationAndLoad();
    }

    void resetPaginationAndLoad() {
        currentPage = 1;
        loadPage();
    }

    private void loadPage() {
        showLoading(true);
        try {
            String criteria = buildCriteria();
            ResponseEntity<PaginatedResponseDto<TeacherDto>> response =
                    service.findAllFilteredByCriteria(criteria, currentPage - 1, pageSize);

            PaginatedResponseDto<TeacherDto> body = response != null ? response.getBody() : null;
            if (body == null) {
                currentPageItems = new ArrayList<>();
                totalElements = 0;
                totalPages = 1;
            } else {
                currentPageItems = body.getContent() != null ? body.getContent() : new ArrayList<>();
                totalElements = body.getTotalElements();
                totalPages    = Math.max(body.getTotalPages(), 1);
            }

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            log.error("Erreur de chargement des enseignants", e);
            Notification.show(I18n.t("teacher.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private String buildCriteria() {
        List<String> parts = new ArrayList<>();
        if (currentStatus != null) {
            parts.add("status = " + currentStatus.name());
        }
        if (currentSearch != null && !currentSearch.isBlank()) {
            parts.add("(firstName ~ " + currentSearch
                    + ", OR lastName ~ " + currentSearch
                    + ", OR email ~ " + currentSearch
                    + ", OR specialization ~ " + currentSearch + ")");
        }
        return String.join(", AND ", parts);
    }

    private void renderCards() {
        cardsContainer.removeAll();

        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.USER_STAR.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("teacher.view.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("teacher.view.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (TeacherDto dto : currentPageItems) {
            cardsContainer.add(new TeacherCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("teacher.view.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("teacher.view.total.count", totalElements));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("teacher-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);
        searchField.setWidth("220px");
        statusFilter.setWidth("140px");
        leftGroup.add(searchField, statusFilter);

        HorizontalLayout centerGroup = new HorizontalLayout();
        centerGroup.setSpacing(true);
        centerGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        pageSizeSelect.setWidth("120px");
        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        centerGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(refreshButton, createButton);

        toolbar.add(leftGroup, centerGroup, rightGroup);
        return toolbar;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        createButton.setEnabled(!show);
    }

    private void openCreateDialog() {
        new CreateTeacherDialog(this, service, this::resetPaginationAndLoad).open();
    }

    // ─── Actions appelées depuis les cartes ─────────────────────────────────

    public void deleteTeacher(TeacherDto dto) {
        new DeleteTeacherDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(TeacherDto dto) {
        try {
            ResponseEntity<TeacherDto> resp = service.findById(dto.getId());
            TeacherDto full = resp != null ? resp.getBody() : null;
            new TeacherDetailsViewDialog(full != null ? full : dto).open();
        } catch (Exception e) {
            log.warn("Cannot load teacher {} details", dto.getId(), e);
            new TeacherDetailsViewDialog(dto).open();
        }
    }

    public void openUpdateDialog(TeacherDto dto) {
        try {
            ResponseEntity<TeacherDto> resp = service.findById(dto.getId());
            TeacherDto full = resp != null ? resp.getBody() : null;
            new UpdateTeacherDialog(this, service, full != null ? full : dto,
                    this::resetPaginationAndLoad).open();
        } catch (Exception e) {
            log.warn("Cannot load teacher {} for update", dto.getId(), e);
            new UpdateTeacherDialog(this, service, dto, this::resetPaginationAndLoad).open();
        }
    }
}