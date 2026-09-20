package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class TeacherCard extends BaseCard<TeacherView, Void> {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TeacherDto teacher;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();
    private Span titleSpan;
    private Span statusChip;

    public TeacherCard(TeacherView parentView, TeacherDto teacher, Runnable onRefresh) {
        super(parentView, null);
        this.teacher = teacher;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";             // ✅ scoped class
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("card__title-row");

        String fullName = teacher.getFullName();
        titleSpan = buildTitleSpan(fullName, fullName + " - " + nvl(teacher.getSpecialization()));

        // ✅ enum → String conversion for buildStatusChip(String key, String label)
        IEnumTeacherStatus.Types status = teacher.getStatus();
        String statusKey = status != null ? status.name() : "";
        String statusLabel = status != null
                ? I18n.t("teacher.status." + status.name().toLowerCase())
                : "-";
        statusChip = buildStatusChip(statusLabel, statusKey);

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("teacher.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(teacher));

        Button editBtn = createEditButton(I18n.t("teacher.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(teacher));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("teacher.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteTeacher(teacher));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createIconRow(VaadinIcon.ENVELOPE,
                I18n.t("teacher.card.email"), nvl(teacher.getEmail())));

        bodyContainer.add(createIconRow(VaadinIcon.PHONE,
                I18n.t("teacher.card.phone"), nvl(teacher.getPhone())));

        bodyContainer.add(createIconRow(VaadinIcon.SPECIALIST,
                I18n.t("teacher.card.specialization"), nvl(teacher.getSpecialization())));

        if (teacher.getQualifications() != null && !teacher.getQualifications().isEmpty()) {
            String qualifs = String.join(", ", teacher.getQualifications());
            bodyContainer.add(createIconRow(VaadinIcon.TASKS,
                    I18n.t("teacher.card.qualifications"), qualifs));
        }

        if (teacher.getHireDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("teacher.card.hire.date"),
                    teacher.getHireDate().format(DATE_FMT)));
        }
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

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");
        valueSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    private static String nvl(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // Rien de spécifique
    }
}