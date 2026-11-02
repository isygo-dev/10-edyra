package eu.isygoit.ui.edyra.pilot.views.schoollife.discipline;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels.IncidentPanel;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;

@RouteScope
@Route(value = "edyra-pilot/discipline", layout = EdyraPilotMainLayout.class)
@PermitAll
public class DisciplineView extends ManagementVerticalView implements HasDynamicTitle {

    @Autowired
    public DisciplineView(IncidentServiceApi incidentService) {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");
        addClassName("school-life-view");

        H2 title = new H2(I18n.t("discipline.view.title"));
        title.addClassName("school-life-header__title");
        Paragraph subtitle = new Paragraph(I18n.t("discipline.view.subtitle"));
        subtitle.addClassName("school-life-header__subtitle");
        add(title, subtitle, new IncidentPanel(incidentService, null));
    }

    @Override
    public String getPageTitle() {
        return I18n.t("discipline.view.title");
    }
}
