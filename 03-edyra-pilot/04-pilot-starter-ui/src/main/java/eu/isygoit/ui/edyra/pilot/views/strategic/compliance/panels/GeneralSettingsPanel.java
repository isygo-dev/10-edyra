package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.panels;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.i18n.I18n;

/**
 * General settings/information panel for the Compliance module.
 * <p>
 * Every block is an {@code .admin-section} card so the panel reads as a
 * vertical list of surfaces that matches the institution settings form.
 */
public class GeneralSettingsPanel extends VerticalLayout {

    public GeneralSettingsPanel() {
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");

        add(buildOverviewSection());
        add(buildStatusSection());
    }

    private Div buildOverviewSection() {
        Div section = new Div();
        section.addClassName("admin-section");
        section.setWidthFull();

        Div header = new Div();
        header.addClassName("admin-section__header");

        Icon ico = VaadinIcon.SHIELD.create();
        ico.addClassName("admin-section__icon");

        H4 title = new H4(I18n.t("compliance.general.title"));
        title.addClassName("admin-section__title");

        header.add(ico, title);

        Paragraph desc = new Paragraph(I18n.t("compliance.general.description"));
        desc.addClassName("admin-section__description");

        section.add(header, desc);
        return section;
    }

    private Div buildStatusSection() {
        Div section = new Div();
        section.addClassName("admin-section");
        section.setWidthFull();

        Div header = new Div();
        header.addClassName("admin-section__header");

        Icon ico = VaadinIcon.CLIPBOARD.create();
        ico.addClassName("admin-section__icon");

        H4 title = new H4(I18n.t("compliance.general.status.title"));
        title.addClassName("admin-section__title");

        header.add(ico, title);

        Div grid = new Div();
        grid.addClassName("cards-grid");
        grid.setWidthFull();

        grid.add(createInfoCard(VaadinIcon.SHIELD, I18n.t("compliance.general.gdpr"),
                I18n.t("compliance.general.gdpr.value")));
        grid.add(createInfoCard(VaadinIcon.CLIPBOARD, I18n.t("compliance.general.audit"),
                I18n.t("compliance.general.audit.value")));
        grid.add(createInfoCard(VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("compliance.general.risk"),
                I18n.t("compliance.general.risk.value")));
        grid.add(createInfoCard(VaadinIcon.WARNING, I18n.t("compliance.general.incident"),
                I18n.t("compliance.general.incident.value")));

        section.add(header, grid);
        return section;
    }

    private Div createInfoCard(VaadinIcon icon, String title, String value) {
        Div card = new Div();
        card.addClassName("card");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Div text = new Div();
        text.addClassName("card__row");

        Div titleSpan = new Div();
        titleSpan.setText(title);
        titleSpan.addClassName("card__title");

        Div valueSpan = new Div();
        valueSpan.setText(value);
        valueSpan.addClassName("card__row-value");

        text.add(titleSpan, valueSpan);
        card.add(iconComponent, text);
        return card;
    }
}