package eu.isygoit.ui.edyra.pilot.views.profile;

import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.edyra.feign.ims.ImsProfileFeignService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.profile.ProfilePageView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;

@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/profile", layout = EdyraPilotMainLayout.class)
@PermitAll
public class PilotProfilePageView extends ProfilePageView implements HasDynamicTitle {

    public PilotProfilePageView(ImsProfileFeignService profileService) {
        super(profileService);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.pilot.nav.profile");
    }
}
