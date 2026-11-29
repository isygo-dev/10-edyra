package eu.isygoit.ui.edyra.studio.views.schoollife.classcouncil;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.schoollife.events.SchoolEventView;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;

@SpringComponent
@RouteScope
@Route(value = "edyra-studio/class-councils", layout = EdyraStudioMainLayout.class)
@PermitAll
public class ClassCouncilView extends SchoolEventView {

    @Autowired
    public ClassCouncilView(CalendarEventFacadeServiceApi calendarService,
                            StaffServiceApi staffService,
                            ParentServiceApi parentService) {
        super(calendarService, staffService, parentService, IEnumEventCategory.Types.CLASS_COUNCIL,
                "schoollife.class-councils.title", "schoollife.class-councils.subtitle",
                "schoollife.class-councils.create", "schoollife.class-councils.search",
                "schoollife.class-councils.empty");
    }
}
