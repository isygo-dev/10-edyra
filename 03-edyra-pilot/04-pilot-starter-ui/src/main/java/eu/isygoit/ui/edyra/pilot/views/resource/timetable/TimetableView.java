package eu.isygoit.ui.edyra.pilot.views.resource.timetable;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolClassService;
import eu.isygoit.service.edyra.TimetableService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.resource.timetable.components.TimetableGrid;
import eu.isygoit.ui.edyra.pilot.views.resource.timetable.dialog.TimetableSlotCreateDialog;
import eu.isygoit.ui.edyra.pilot.views.resource.timetable.dialog.TimetableSlotDeleteDialog;
import eu.isygoit.ui.edyra.pilot.views.resource.timetable.dialog.TimetableSlotUpdateDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/timetables", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des emplois du temps")
@PermitAll
public class TimetableView extends ManagementVerticalView {

    private final TimetableService timetableService;
    private final SchoolClassService schoolClassService;

    private final ComboBox<SchoolClassDto> classCombo = new ComboBox<>();
    private final ComboBox<String> weekCombo = new ComboBox<>();
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final Button createSlotButton = new Button(I18n.t("timetable.view.create.slot"), new Icon(VaadinIcon.PLUS));
    private final ProgressBar loadingBar = new ProgressBar();

    private TimetableGrid timetableGrid;
    private TimetableDto currentTimetable;
    private List<SchoolClassDto> allClasses;

    @Autowired
    public TimetableView(TimetableService timetableService, SchoolClassService schoolClassService) {
        this.timetableService = timetableService;
        this.schoolClassService = schoolClassService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("timetable-view");

        H2 header = new H2(I18n.t("timetable.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        timetableGrid = new TimetableGrid(this, timetableService);
        timetableGrid.setWidthFull();
        add(timetableGrid);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        // Chargement initial
        loadClasses();
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.addClassName("timetable-toolbar");

        classCombo.setLabel(I18n.t("timetable.view.filter.class"));
        classCombo.setItemLabelGenerator(SchoolClassDto::getName);
        classCombo.setWidth("200px");
        classCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                loadTimetableForClass(e.getValue().getId());
            }
        });

        weekCombo.setLabel(I18n.t("timetable.view.filter.week"));
        weekCombo.setItems("Semaine en cours", "Semaine prochaine", "Semaine dernière");
        weekCombo.setValue("Semaine en cours");
        weekCombo.setWidth("180px");
        weekCombo.addValueChangeListener(e -> {
            if (classCombo.getValue() != null) {
                loadTimetableForClass(classCombo.getValue().getId());
            }
        });

        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshButton.addClickListener(e -> {
            if (classCombo.getValue() != null) {
                loadTimetableForClass(classCombo.getValue().getId());
            }
        });

        createSlotButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createSlotButton.setVisible(false); // visible quand un emploi du temps est chargé
        createSlotButton.addClickListener(e -> openCreateSlotDialog());

        HorizontalLayout leftGroup = new HorizontalLayout(classCombo, weekCombo);
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        HorizontalLayout rightGroup = new HorizontalLayout(refreshButton, createSlotButton);
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);

        toolbar.add(leftGroup, rightGroup);
        toolbar.expand(leftGroup);
        return toolbar;
    }

    private void loadClasses() {
        showLoading(true);
        try {
            allClasses = schoolClassService.findAll();
            classCombo.setItems(allClasses);
            if (!allClasses.isEmpty()) {
                classCombo.setValue(allClasses.get(0));
            }
        } catch (Exception e) {
            log.error("Erreur lors du chargement des classes", e);
            Notification.show(I18n.t("timetable.view.load.classes.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void loadTimetableForClass(Long classId) {
        showLoading(true);
        try {
            // On simule une récupération par classe
            currentTimetable = timetableService.findByClassId(classId)
                    .orElseGet(() -> {
                        // Créer un emploi du temps vide pour cette classe
                        SchoolClassDto cls = schoolClassService.findById(classId).orElse(null);
                        if (cls != null) {
                            TimetableDto newTt = TimetableDto.builder()
                                    .classId(classId)
                                    .className(cls.getName())
                                    .weekStartDate(LocalDate.now().with(java.time.DayOfWeek.MONDAY))
                                    .weekEndDate(LocalDate.now().with(java.time.DayOfWeek.SUNDAY))
                                    .status(TimetableDto.TimetableStatus.DRAFT)
                                    .build();
                            return timetableService.save(newTt);
                        }
                        return null;
                    });

            if (currentTimetable != null) {
                timetableGrid.setTimetable(currentTimetable);
                createSlotButton.setVisible(true);
            } else {
                timetableGrid.setTimetable(null);
                createSlotButton.setVisible(false);
                Notification.show(I18n.t("timetable.view.no.timetable"), 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
            }
        } catch (Exception e) {
            log.error("Erreur lors du chargement de l'emploi du temps", e);
            Notification.show(I18n.t("timetable.view.load.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        timetableGrid.setVisible(!show);
        refreshButton.setEnabled(!show);
        createSlotButton.setEnabled(!show);
    }

    // ─── Actions ─────────────────────────────────────────────────────────────

    public void openCreateSlotDialog() {
        if (currentTimetable == null) return;
        new TimetableSlotCreateDialog(this, timetableService, currentTimetable, this::refreshTimetable).open();
    }

    public void openUpdateSlotDialog(TimetableSlotDto slot) {
        if (currentTimetable == null) return;
        new TimetableSlotUpdateDialog(this, timetableService, currentTimetable, slot, this::refreshTimetable).open();
    }

    public void deleteSlot(TimetableSlotDto slot) {
        if (currentTimetable == null) return;
        new TimetableSlotDeleteDialog(this, timetableService, currentTimetable, slot, this::refreshTimetable).open();
    }

    public void refreshTimetable() {
        if (currentTimetable != null) {
            loadTimetableForClass(currentTimetable.getClassId());
        }
    }
}