package eu.isygoit.ui.edyra.studio;

import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextPanel;
import eu.isygoit.ui.edyra.studio.dashboard.TeacherDashboardSection;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Teacher dashboard entry point. Data comes from PILOT through
 * {@code edyra-pilot-shared} contracts, never from a local copy.
 */
@RouteAlias(value = "edyra-studio/home", layout = EdyraStudioMainLayout.class)
@RouteAlias(value = "edyra-studio/dashboard", layout = EdyraStudioMainLayout.class)
@SpringComponent
@RouteScope
@Route(value = "edyra-studio", layout = EdyraStudioMainLayout.class)
public class EdyraStudioMainView extends ManagementVerticalView implements HasDynamicTitle {

    @Autowired
    public EdyraStudioMainView(TeacherContextHolder teacherContextHolder,
                               TeacherScheduleServiceApi teacherScheduleService) {
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassNames("management-view", "edyra-studio-dashboard");

        add(new PageHeader("edyra.studio.dashboard.title", "edyra.studio.dashboard.subtitle"));
        add(new TeacherContextPanel(teacherContextHolder));
        add(new TeacherDashboardSection(teacherContextHolder, teacherScheduleService));
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.dashboard.title");
    }
}
