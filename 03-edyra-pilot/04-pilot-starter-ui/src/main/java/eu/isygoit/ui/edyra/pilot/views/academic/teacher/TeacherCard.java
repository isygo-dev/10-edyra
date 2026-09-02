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
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class TeacherCard extends BaseCard<TeacherView, Void> {

    private final TeacherDto teacher;
    private final Runnable onRefresh;

    private Span titleSpan;
    private Span statusChip;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public TeacherCard(TeacherView parentView, TeacherDto teacher, Runnable onRefresh) {
        super(parentView, null);
        this.teacher = teacher;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("teacher-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "teacher-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("teacher-card__title-row");

        String fullName = teacher.getFullName();
        titleSpan = buildTitleSpan(fullName, fullName + " - " + teacher.getSpecialization());

        statusChip = buildStatusChip(teacher.getStatus(), teacher.getStatus());
        applyChipColor(statusChip, ChipColor.fromStatus(teacher.getStatus()));

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("teacher.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(teacher));

        Button editBtn = createEditButton(I18n.t("teacher.card.edit.tooltip"), () -> parentView.openUpdateDialog(teacher));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("teacher.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteTeacher(teacher));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Email
        bodyContainer.add(createIconRow(VaadinIcon.ENVELOPE, I18n.t("teacher.card.email"), teacher.getEmail()));

        // Téléphone
        bodyContainer.add(createIconRow(VaadinIcon.PHONE, I18n.t("teacher.card.phone"), teacher.getPhone()));

        // Spécialisation
        bodyContainer.add(createIconRow(VaadinIcon.SPECIALIST, I18n.t("teacher.card.specialization"), teacher.getSpecialization()));

        // Qualifications (si présentes)
        if (teacher.getQualifications() != null && !teacher.getQualifications().isEmpty()) {
            String qualifs = String.join(", ", teacher.getQualifications());
            bodyContainer.add(createIconRow(VaadinIcon.TASKS, I18n.t("teacher.card.qualifications"), qualifs));
        }

        // Date d'embauche
        if (teacher.getHireDate() != null) {
            String hireDate = teacher.getHireDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("teacher.card.hire.date"), hireDate));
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
        iconComponent.addClassName("teacher-card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("teacher-card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("teacher-card__row-value");
        valueSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // Rien de spécifique
    }
}