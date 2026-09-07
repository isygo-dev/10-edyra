package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.panels;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.i18n.I18n;

/**
 * General settings/information panel for the Compliance module.
 * Displays an overview of compliance status and quick links.
 */
public class GeneralSettingsPanel extends VerticalLayout {

    public GeneralSettingsPanel() {
        setPadding(true);
        setSpacing(true);
        setWidthFull();
        addClassName("general-settings-panel");

        H3 title = new H3(I18n.t("compliance.general.title"));
        title.addClassName(LumoUtility.FontSize.LARGE);
        title.addClassName(LumoUtility.Margin.Bottom.SMALL);

        Div infoBox = new Div();
        infoBox.addClassName("info-box");
        infoBox.setWidthFull();

        Paragraph desc = new Paragraph(I18n.t("compliance.general.description"));
        desc.addClassName(LumoUtility.TextColor.SECONDARY);

        // Quick info cards (stylized)
        Div grid = new Div();
        grid.addClassName("cards-grid");
        grid.setWidthFull();

        grid.add(createInfoCard(VaadinIcon.SHIELD, I18n.t("compliance.general.gdpr"), "RGPD 2025 - Conforme"));
        grid.add(createInfoCard(VaadinIcon.CLIPBOARD, I18n.t("compliance.general.audit"), "Dernier audit : 15/02/2025"));
        grid.add(createInfoCard(VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("compliance.general.risk"), "2 risques actifs"));
        grid.add(createInfoCard(VaadinIcon.WARNING, I18n.t("compliance.general.incident"), "1 incident en cours"));

        infoBox.add(desc, grid);
        add(title, infoBox);
    }

    private Div createInfoCard(VaadinIcon icon, String title, String value) {
        Div card = new Div();
        card.addClassName("card");
        card.addClassName("card--compact");
        com.vaadin.flow.component.icon.Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");
        com.vaadin.flow.component.html.Span titleSpan = new com.vaadin.flow.component.html.Span(title);
        titleSpan.addClassName("card__title");
        com.vaadin.flow.component.html.Span valueSpan = new com.vaadin.flow.component.html.Span(value);
        valueSpan.addClassName("card__row-value");
        card.add(iconComponent, titleSpan, valueSpan);
        return card;
    }
}