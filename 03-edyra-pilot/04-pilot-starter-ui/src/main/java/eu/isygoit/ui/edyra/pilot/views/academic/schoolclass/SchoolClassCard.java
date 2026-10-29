package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public class SchoolClassCard extends BaseCard<SchoolClassView, Void> {

    private final SchoolClassMinDto schoolClass;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();
    private Span titleSpan;
    private Span statusChip;
    private ContextMenu currentContextMenu;

    public SchoolClassCard(SchoolClassView parentView, SchoolClassMinDto schoolClass, Runnable onRefresh) {
        super(parentView, null);
        this.schoolClass = schoolClass;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("card__title-row");

        // Title is now just the class name; the level is shown as its own row below
        // (previously it was concatenated here as "name (level)").
        String displayName = nz(schoolClass.getName());
        titleSpan = buildTitleSpan(displayName, displayName);

        statusChip = schoolClass.getStatus() != null
                ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                schoolClass.getStatus(), "school.class.status")
                : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN");

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("school.class.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(schoolClass));

        Button editBtn = createEditButton(I18n.t("school.class.card.edit.tooltip"),
                () -> parentView.updateClass(schoolClass));

        Button archiveBtn = createIconButton(VaadinIcon.ARCHIVE, I18n.t("school.class.card.archive.tooltip"));
        archiveBtn.addThemeVariants(ButtonVariant.LUMO_WARNING);
        archiveBtn.setVisible(schoolClass.getStatus() == IEnumClassStatus.Types.ACTIVE);
        archiveBtn.addClickListener(e -> parentView.archiveClass(schoolClass));

        Button duplicateBtn = createIconButton(VaadinIcon.COPY, I18n.t("school.class.card.duplicate.tooltip"));
        duplicateBtn.addClickListener(e -> parentView.duplicateClass(schoolClass));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("school.class.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteClass(schoolClass));

        Button moreBtn = createIconButton(VaadinIcon.ELLIPSIS_DOTS_V, I18n.t("school.class.card.more.tooltip"));
        attachContextMenu(moreBtn);

        return List.of(detailsBtn, editBtn, archiveBtn, duplicateBtn, deleteBtn, moreBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Level — the write-side code (falls back to the resolved name when the
        // card is fed with a full DTO; SchoolClassMinDto only carries the code).
        bodyContainer.add(createIconRow(VaadinIcon.ACADEMY_CAP,
                I18n.t("school.class.card.level"),
                levelDisplay()));

        // School year — write-side code, prefixed with its name when the parent
        // view already resolved it.
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR,
                I18n.t("school.class.card.school.year"),
                SchoolClassView.yearDisplayName(schoolClass)));

        // Section — code of the linked SchoolSection.
        bodyContainer.add(createIconRow(VaadinIcon.TAG,
                I18n.t("school.class.card.section"),
                nz(schoolClass.getSection())));

        // Headcount.
        int students = schoolClass.getStudentCount() != null ? schoolClass.getStudentCount() : 0;
        String studentCount = students + " / "
                + (schoolClass.getMaxStudents() != null ? schoolClass.getMaxStudents() : "?");
        bodyContainer.add(createIconRow(VaadinIcon.USERS,
                I18n.t("school.class.card.students"), studentCount));
    }

    /**
     * Level label for the card. {@link SchoolClassMinDto} only exposes the
     * write-side business code — the resolved {@code SchoolLevelDto} lives on
     * the detail DTO — so this returns the code and the parent view's helper
     * decides whether to prefix it.
     */
    private String levelDisplay() {
        String code = SchoolClassView.levelDisplayName(schoolClass);
        return nz(code);
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value != null ? value : "");
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");
        valueSpan.addClassName("edyra-academic-schoolclass-school-class-card-value-span-35f8f43");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    /* ==================================================================
     * Context menu
     * ================================================================== */

    private void attachContextMenu(Button button) {
        if (currentContextMenu != null) {
            currentContextMenu.setTarget(null);
            currentContextMenu.removeAll();
        }
        ContextMenu contextMenu = new ContextMenu();
        contextMenu.setTarget(button);
        contextMenu.setOpenOnClick(true);
        populateContextMenu(contextMenu);
        currentContextMenu = contextMenu;
    }

    private void populateContextMenu(ContextMenu contextMenu) {
        contextMenu.getItems().clear();

        MenuItem studentsItem = createMenuItem(contextMenu, VaadinIcon.USERS,
                I18n.t("school.class.card.menu.students"));
        studentsItem.addClickListener(e ->
                Notification.show(I18n.t("school.class.card.menu.students.notif", schoolClass.getName()),
                        5000, Notification.Position.BOTTOM_END));

        MenuItem timetableItem = createMenuItem(contextMenu, VaadinIcon.CALENDAR,
                I18n.t("school.class.card.menu.timetable"));
        timetableItem.addClickListener(e ->
                Notification.show(I18n.t("school.class.card.menu.timetable.notif", schoolClass.getName()),
                        5000, Notification.Position.BOTTOM_END));

        MenuItem exportItem = createMenuItem(contextMenu, VaadinIcon.DOWNLOAD,
                I18n.t("school.class.card.menu.export"));
        exportItem.addClickListener(e ->
                Notification.show(I18n.t("school.class.card.menu.export.notif", schoolClass.getName()),
                        5000, Notification.Position.BOTTOM_END));

        if (schoolClass.getStatus() == IEnumClassStatus.Types.ACTIVE) {
            MenuItem archiveItem = createMenuItem(contextMenu, VaadinIcon.ARCHIVE,
                    I18n.t("school.class.card.menu.archive"));
            archiveItem.addClickListener(e -> parentView.archiveClass(schoolClass));
        }

        if (schoolClass.getStatus() == IEnumClassStatus.Types.ARCHIVED
                || schoolClass.getStatus() == IEnumClassStatus.Types.GRADUATED) {
            MenuItem restoreItem = createMenuItem(contextMenu, VaadinIcon.REFRESH,
                    I18n.t("school.class.card.menu.restore"));
            // goes through the view → service.update(...)
            restoreItem.addClickListener(e -> parentView.restoreClass(schoolClass));
        }
    }

    private MenuItem createMenuItem(ContextMenu menu, VaadinIcon icon, String label) {
        HorizontalLayout layout = new HorizontalLayout(icon.create(), new Span(label));
        layout.setSpacing(true);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        return menu.addItem(layout);
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, schoolClass.getCode());
    }
}