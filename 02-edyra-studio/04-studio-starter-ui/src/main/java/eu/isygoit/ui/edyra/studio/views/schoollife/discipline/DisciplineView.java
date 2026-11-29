package eu.isygoit.ui.edyra.studio.views.schoollife.discipline;

import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.FloatingRefreshButton;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.schoollife.SchoolLifeViewSupport;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.panels.IncidentPanel;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;

@SpringComponent
@RouteScope
@Route(value = "edyra-studio/discipline", layout = EdyraStudioMainLayout.class)
@PermitAll
public class DisciplineView extends ManagementVerticalView implements HasDynamicTitle {

    @Autowired
    public DisciplineView(IncidentServiceApi incidentService, AnnexServiceApi annexService) {
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("school-life-view");
        IncidentPanel incidentPanel = new IncidentPanel(incidentService, annexService, null);
        add(SchoolLifeViewSupport.header("discipline.view.title", "discipline.view.subtitle"),
                incidentPanel, new FloatingRefreshButton(incidentPanel::refresh));
    }

    @Override
    public String getPageTitle() {
        return I18n.t("discipline.view.title");
    }
}
