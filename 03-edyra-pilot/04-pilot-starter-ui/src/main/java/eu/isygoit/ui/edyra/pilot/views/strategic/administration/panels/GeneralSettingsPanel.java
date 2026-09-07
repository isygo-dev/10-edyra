package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.i18n.I18n;

public class GeneralSettingsPanel extends VerticalLayout {

    public GeneralSettingsPanel() {
        setPadding(true);
        setSpacing(true);
        addClassName("general-settings-panel");

        H3 sectionTitle = new H3(I18n.t("administration.general.section.title"));
        sectionTitle.addClassName(LumoUtility.FontSize.LARGE);
        sectionTitle.addClassName(LumoUtility.Margin.Bottom.SMALL);

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.setWidthFull();
        form.addClassName("general-settings-form");

        // Identity
        TextField schoolName = new TextField(I18n.t("administration.field.school.name"));
        schoolName.setValue("Lycée International de Paris");
        schoolName.setRequired(true);
        schoolName.setWidthFull();

        TextField schoolShortName = new TextField(I18n.t("administration.field.school.shortname"));
        schoolShortName.setValue("LIP");
        schoolShortName.setWidthFull();

        TextField schoolType = new TextField(I18n.t("administration.field.school.type"));
        schoolType.setValue("Lycée général et technologique");
        schoolType.setWidthFull();

        // Address
        TextField address = new TextField(I18n.t("administration.field.address"));
        address.setValue("123 rue de la République, 75010 Paris");
        address.setWidthFull();

        TextField postalCode = new TextField(I18n.t("administration.field.postal.code"));
        postalCode.setValue("75010");
        postalCode.setWidthFull();

        TextField city = new TextField(I18n.t("administration.field.city"));
        city.setValue("Paris");
        city.setWidthFull();

        // Contact
        TextField phone = new TextField(I18n.t("administration.field.phone"));
        phone.setValue("+33 1 42 34 56 78");
        phone.setWidthFull();

        EmailField email = new EmailField(I18n.t("administration.field.email"));
        email.setValue("contact@lycee-international.fr");
        email.setWidthFull();

        TextField website = new TextField(I18n.t("administration.field.website"));
        website.setValue("https://www.lycee-international.fr");
        website.setWidthFull();

        // Administration
        TextField principal = new TextField(I18n.t("administration.field.principal"));
        principal.setValue("Mme. Isabelle Durand");
        principal.setWidthFull();

        TextField vicePrincipal = new TextField(I18n.t("administration.field.vice.principal"));
        vicePrincipal.setValue("M. Jean-Pierre Lefèvre");
        vicePrincipal.setWidthFull();

        // Academic info
        TextField academicLevels = new TextField(I18n.t("administration.field.academic.levels"));
        academicLevels.setValue("Collège, Lycée, BTS");
        academicLevels.setWidthFull();

        TextField studentCount = new TextField(I18n.t("administration.field.student.count"));
        studentCount.setValue("1450");
        studentCount.setWidthFull();

        // Save button
        Button saveBtn = new Button(I18n.t("administration.button.save"), VaadinIcon.CHECK.create());
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveBtn.addClassName("save-button");
        saveBtn.addClickListener(e -> {
            Notification.show(I18n.t("administration.save.success"), 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        Div saveWrapper = new Div(saveBtn);
        saveWrapper.addClassName("save-button-wrapper");

        form.add(schoolName, schoolShortName, schoolType);
        form.add(address, postalCode, city);
        form.add(phone, email, website);
        form.add(principal, vicePrincipal);
        form.add(academicLevels, studentCount);
        form.add(saveWrapper, 2);

        add(sectionTitle, form);
    }
}