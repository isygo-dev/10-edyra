package eu.isygoit.ui.edyra.pilot.views.resource.student;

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
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class StudentCard extends BaseCard<StudentView, Void> {

    private final StudentDto student;
    private final Runnable onRefresh;

    private Span titleSpan;
    private Span statusChip;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public StudentCard(StudentView parentView, StudentDto student, Runnable onRefresh) {
        super(parentView, null);
        this.student = student;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("student-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "student-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("student-card__title-row");

        String fullName = student.getFirstName() + " " + student.getLastName();
        titleSpan = buildTitleSpan(fullName, fullName);

        statusChip = buildStatusChip(student.getStatus(), student.getStatus());
        applyChipColor(statusChip, ChipColor.fromStatus(student.getStatus()));

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("student.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(student));

        Button editBtn = createEditButton(I18n.t("student.card.edit.tooltip"), () -> parentView.openUpdateDialog(student));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("student.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteStudent(student));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Email
        bodyContainer.add(createIconRow(VaadinIcon.ENVELOPE, I18n.t("student.card.email"), student.getEmail()));

        // Téléphone
        bodyContainer.add(createIconRow(VaadinIcon.PHONE, I18n.t("student.card.phone"), student.getPhone()));

        // Date de naissance
        if (student.getBirthDate() != null) {
            String birthDate = student.getBirthDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("student.card.birth.date"), birthDate));
        }

        // Date d'inscription
        if (student.getEnrollmentDate() != null) {
            String enrollDate = student.getEnrollmentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            bodyContainer.add(createIconRow(VaadinIcon.DATE_INPUT, I18n.t("student.card.enrollment.date"), enrollDate));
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
        iconComponent.addClassName("student-card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("student-card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("student-card__row-value");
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