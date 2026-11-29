package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolSectionMinDto;
import eu.isygoit.enums.IEnumSectionStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.AdministrationView;

import java.util.List;

public class SchoolSectionCard extends BaseCodeAssignableCard<AdministrationView, Void, SchoolSectionMinDto> {

    private final SchoolSectionMinDto section;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SchoolSectionCard(AdministrationView parentView, SchoolSectionMinDto section, Runnable onRefresh) {
        super(parentView, null, section);
        this.section = section;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Span nameSpan = buildTitleSpan(section.getName(), section.getName());
        nameSpan.addClassName("card__title");

        boolean active = IEnumSectionStatus.Types.ACTIVE.equals(section.getStatus());
        String activeLabel = active ? I18n.t("school.section.active") : I18n.t("school.section.inactive");
        Span activeChip = buildActiveChip(activeLabel, active);

        footerStatusTag = activeChip;
        titleRow.add(nameSpan);
        titleRow.expand(nameSpan);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("school.section.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openSectionDetailsDialog(section));

        Button editBtn = createEditButton(I18n.t("school.section.edit.tooltip"),
                () -> parentView.openSectionUpdateDialog(section));

        Button toggleBtn = createToggleButton(
                IEnumSectionStatus.Types.ACTIVE.equals(section.getStatus()),
                I18n.t("school.section.toggle.enable.tooltip"),
                I18n.t("school.section.toggle.disable.tooltip"),
                () -> parentView.toggleActiveSection(section)
        );

        Button deleteBtn = createDeleteButton(I18n.t("school.section.delete.tooltip"),
                () -> parentView.deleteSection(section));

        return List.of(detailsBtn, editBtn, toggleBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        // no additional rows for a section — code shown as a badge in the header
    }

    private Span buildActiveChip(String label, boolean active) {
        return eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.ofLabel(
                label, active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }

    @Override
    protected String codeOf(SchoolSectionMinDto object) {
        return object.getCode();
    }
}