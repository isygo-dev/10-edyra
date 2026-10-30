package eu.isygoit.ui.edyra.pilot.views.academic.subject;

import com.vaadin.flow.component.AttachEvent;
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
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

/**
 * Card view for a single {@link SubjectMinDto}.
 *
 * <p>The catalogue row no longer shows {@code coefficient} or
 * {@code weeklyHours} — those are per-level and live in the details view
 * (Levels tab) and the edit dialog (Levels tab).
 */
public class SubjectCard extends BaseCard<SubjectView, Void> {

    private final SubjectMinDto subject;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SubjectCard(SubjectView parentView, SubjectMinDto subject, Runnable onRefresh) {
        super(parentView, null);
        this.subject = subject;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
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

        String code = subject.getCode();
        String name = subject.getName();
        String displayName = (code != null ? code : "") + " - " + (name != null ? name : "");
        if (displayName.isBlank() || "-".equals(displayName.trim())) {
            displayName = "-";
        }

        Span titleSpan = buildTitleSpan(displayName, displayName);

        Span statusChip = subject.getStatus() != null
                ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                subject.getStatus(), "subject.status")
                : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN");

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("subject.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(subject));

        Button editBtn = createEditButton(I18n.t("subject.card.edit.tooltip"),
                () -> parentView.updateSubject(subject));

        Button archiveBtn = createIconButton(VaadinIcon.ARCHIVE, I18n.t("subject.card.archive.tooltip"));
        archiveBtn.addThemeVariants(ButtonVariant.LUMO_WARNING);
        archiveBtn.setVisible(subject.getStatus() == IEnumSubjectStatus.Types.ACTIVE);
        archiveBtn.addClickListener(e -> parentView.archiveSubject(subject));

        Button duplicateBtn = createIconButton(VaadinIcon.COPY, I18n.t("subject.card.duplicate.tooltip"));
        duplicateBtn.addClickListener(e -> parentView.duplicateSubject(subject));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("subject.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteSubject(subject));

        return List.of(detailsBtn, editBtn, archiveBtn, duplicateBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("subject.card.code"), nz(subject.getCode())));
        bodyContainer.add(createIconRow(VaadinIcon.FOLDER, I18n.t("subject.card.category"),
                subject.getCategory() != null
                        ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                        SubjectCategoryLabels.label(subject.getCategory()), subject.getCategory().name())
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN")));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        return createIconRow(icon, label, new Span(value != null ? value : ""));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, Component value) {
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

        value.addClassName(LumoUtility.FontSize.XSMALL);
        value.addClassName("card__row-value");
        value.addClassName("edyra-academic-subject-subject-card-value-span-35f8f43");

        row.add(iconComponent, labelSpan, value);
        row.expand(value);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, subject.getCode());
    }
}