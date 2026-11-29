package eu.isygoit.ui.edyra.studio.views.academic.timetable;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.popover.PopoverPosition;
import eu.isygoit.i18n.I18n;

public class TimetableAccordionSection extends HorizontalLayout {

    private final Details details;

    public TimetableAccordionSection(String title, String explanation, Requirement requirement,
                                     Component content) {
        HorizontalLayout summary = new HorizontalLayout();
        summary.setWidthFull();
        summary.setPadding(false);
        summary.setSpacing(true);
        summary.setAlignItems(FlexComponent.Alignment.CENTER);
        Span titleLabel = new Span(title);
        titleLabel.addClassName("timetable-section-title");
        summary.add(titleLabel);
        summary.expand(titleLabel);
        if (requirement != Requirement.NONE) {
            Span status = new Span(I18n.t("timetable.configuration.section."
                    + requirement.name().toLowerCase()));
            status.addClassName("timetable-section-status");
            status.addClassName("timetable-section-status-" + requirement.name().toLowerCase());
            summary.add(status);
        }

        details = new Details(summary, content);
        // every section of the configuration page is expanded when the page opens
        details.setOpened(true);
        details.setWidthFull();
        details.addClassName("timetable-section-accordion");

        Button helpButton = new Button(VaadinIcon.QUESTION_CIRCLE_O.create());
        helpButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_CONTRAST);
        helpButton.addClassName("timetable-section-help");
        helpButton.setAriaLabel(I18n.t("timetable.configuration.help.action"));

        Popover helpPopover = new Popover();
        helpPopover.setTarget(helpButton);
        helpPopover.setOpenOnClick(true);
        helpPopover.setOpenOnHover(false);
        helpPopover.setOpenOnFocus(false);
        helpPopover.setPosition(PopoverPosition.BOTTOM_END);
        helpPopover.add(new Paragraph(explanation));

        setWidthFull();
        setPadding(false);
        setSpacing(false);
        setAlignItems(FlexComponent.Alignment.START);
        add(details, helpButton);
        expand(details);
        addClassName("timetable-section-row");
    }

    public void setOpened(boolean opened) {
        details.setOpened(opened);
    }

    public enum Requirement {
        REQUIRED,
        OPTIONAL,
        NONE
    }
}
