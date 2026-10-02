package eu.isygoit.ui.edyra.pilot.views.profile;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import eu.isygoit.edyra.feign.ims.ImsProfileFeignService;
import eu.isygoit.ui.common.profile.ProfilePageView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;

@VaadinSessionScope
@Route(value = "edyra-pilot/profile", layout = EdyraPilotMainLayout.class)
@PageTitle("Profile")
@PermitAll
public class PilotProfilePageView extends ProfilePageView {

    public PilotProfilePageView(ImsProfileFeignService profileService) {
        super(profileService);
    }
}
