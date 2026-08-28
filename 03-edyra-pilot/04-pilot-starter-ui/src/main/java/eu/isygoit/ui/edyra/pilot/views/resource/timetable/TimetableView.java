package eu.isygoit.ui.edyra.pilot.views.resource.timetable;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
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
import com.vaadin.flow.component.datepicker.DatePicker;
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
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/timetables", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des emplois du temps")
@PermitAll
public class TimetableView extends ManagementVerticalView {

    private final TimetableService timetableService;
    private final SchoolClassService schoolClassService;

    private final ComboBox<SchoolClassDto> classCombo = new ComboBox<>();
    private final ComboBox<TimetableDto> versionCombo = new ComboBox<>();
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final Button createSlotButton = new Button(I18n.t("timetable.view.create.slot"), new Icon(VaadinIcon.PLUS));
    private final Button closeVersionButton = new Button(I18n.t("timetable.view.close.version"), new Icon(VaadinIcon.ARCHIVE));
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
                loadVersionsForClass(e.getValue().getId());
            }
        });

        versionCombo.setLabel(I18n.t("timetable.view.filter.version"));
        versionCombo.setItemLabelGenerator(tt -> tt.getStartDate() + " - " + (tt.getEndDate() != null ? tt.getEndDate() : "Actuel"));
        versionCombo.setWidth("250px");
        versionCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                loadTimetable(e.getValue().getId());
            }
        });

        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshButton.addClickListener(e -> {
            if (classCombo.getValue() != null) {
                loadVersionsForClass(classCombo.getValue().getId());
            }
        });

        createSlotButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createSlotButton.setVisible(false);
        createSlotButton.addClickListener(e -> openCreateSlotDialog());

        closeVersionButton.addThemeVariants(ButtonVariant.LUMO_WARNING);
        closeVersionButton.setVisible(false);
        closeVersionButton.addClickListener(e -> openCloseVersionDialog());

        HorizontalLayout leftGroup = new HorizontalLayout(classCombo, versionCombo);
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        HorizontalLayout rightGroup = new HorizontalLayout(refreshButton, createSlotButton, closeVersionButton);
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

    private void loadVersionsForClass(Long classId) {
        showLoading(true);
        try {
            List<TimetableDto> versions = timetableService.findByClassId(classId);
            if (versions.isEmpty()) {
                // Créer un emploi du temps par défaut
                SchoolClassDto cls = schoolClassService.findById(classId).orElse(null);
                if (cls != null) {
                    TimetableDto newTt = TimetableDto.builder()
                            .classId(classId)
                            .className(cls.getName())
                            .startDate(LocalDate.now().with(java.time.DayOfWeek.MONDAY))
                            .endDate(null)
                            .status(TimetableDto.TimetableStatus.ACTIVE)
                            .name(I18n.t("timetable.default.name", cls.getName()))
                            .build();
                    currentTimetable = timetableService.save(newTt);
                    versions = List.of(currentTimetable);
                } else {
                    versionCombo.setItems();
                    versionCombo.setVisible(false);
                    timetableGrid.setTimetable(null);
                    createSlotButton.setVisible(false);
                    closeVersionButton.setVisible(false);
                    return;
                }
            } else {
                // Sélectionner la version active par défaut (celle avec endDate null)
                Optional<TimetableDto> active = versions.stream().filter(t -> t.getEndDate() == null).findFirst();
                if (active.isPresent()) {
                    currentTimetable = active.get();
                } else {
                    // Sinon prendre la plus récente
                    currentTimetable = versions.get(0);
                }
            }
            versionCombo.setItems(versions);
            versionCombo.setValue(currentTimetable);
            versionCombo.setVisible(true);
            loadTimetable(currentTimetable.getId());
        } catch (Exception e) {
            log.error("Erreur lors du chargement des versions", e);
            Notification.show(I18n.t("timetable.view.load.versions.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void loadTimetable(Long timetableId) {
        showLoading(true);
        try {
            Optional<TimetableDto> opt = timetableService.findById(timetableId);
            if (opt.isPresent()) {
                currentTimetable = opt.get();
                timetableGrid.setTimetable(currentTimetable);
                createSlotButton.setVisible(currentTimetable.getEndDate() == null); // modifiable si actif
                closeVersionButton.setVisible(currentTimetable.getEndDate() == null); // clôturable si actif
                // Mettre à jour la sélection dans la combo si nécessaire
                if (!versionCombo.getValue().equals(currentTimetable)) {
                    versionCombo.setValue(currentTimetable);
                }
            } else {
                timetableGrid.setTimetable(null);
                createSlotButton.setVisible(false);
                closeVersionButton.setVisible(false);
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
        closeVersionButton.setEnabled(!show);
    }

    // ─── Actions ─────────────────────────────────────────────────────────────

    public void openCreateSlotDialog() {
        if (currentTimetable == null || currentTimetable.getEndDate() != null) return;
        new TimetableSlotCreateDialog(this, timetableService, currentTimetable, this::refreshCurrentTimetable).open();
    }

    public void openCreateSlotDialog(DayOfWeek day, LocalTime start) {
        if (currentTimetable == null || currentTimetable.getEndDate() != null) return;
        new TimetableSlotCreateDialog(this, timetableService, currentTimetable, day, start, this::refreshCurrentTimetable).open();
    }

    public void openUpdateSlotDialog(TimetableSlotDto slot) {
        if (currentTimetable == null || currentTimetable.getEndDate() != null) return;
        new TimetableSlotUpdateDialog(this, timetableService, currentTimetable, slot, this::refreshCurrentTimetable).open();
    }

    public void deleteSlot(TimetableSlotDto slot) {
        if (currentTimetable == null || currentTimetable.getEndDate() != null) return;
        new TimetableSlotDeleteDialog(this, timetableService, currentTimetable, slot, this::refreshCurrentTimetable).open();
    }

    public void refreshCurrentTimetable() {
        if (currentTimetable != null) {
            loadTimetable(currentTimetable.getId());
            // Recharger également les versions dans la combo
            loadVersionsForClass(currentTimetable.getClassId());
        }
    }

    private void openCloseVersionDialog() {
        if (currentTimetable == null || currentTimetable.getEndDate() != null) return;
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.close.version.title"));

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.setSpacing(true);

        DatePicker datePicker = new DatePicker(I18n.t("timetable.close.version.date"));
        datePicker.setValue(LocalDate.now());
        datePicker.setRequired(true);

        Button confirmButton = new Button(I18n.t("timetable.close.version.confirm"), e -> {
            LocalDate closingDate = datePicker.getValue();
            if (closingDate == null) {
                Notification.show(I18n.t("timetable.close.version.error.date"), 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            try {
                TimetableDto newTt = timetableService.closeAndCreateNew(currentTimetable.getId(), closingDate);
                Notification.show(I18n.t("timetable.close.version.success"), 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                // Recharger les versions et sélectionner la nouvelle
                loadVersionsForClass(currentTimetable.getClassId());
                // Sélectionner la nouvelle version
                versionCombo.setValue(newTt);
                loadTimetable(newTt.getId());
            } catch (Exception ex) {
                Notification.show(I18n.t("timetable.close.version.error", ex.getMessage()), 5000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button(I18n.t("timetable.close.version.cancel"), e -> dialog.close());
        cancelButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        layout.add(datePicker);
        dialog.add(layout);
        dialog.getFooter().add(cancelButton, confirmButton);
        dialog.open();
    }
}