package eu.isygoit.ui.edyra.studio.views.profile;

import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.edyra.feign.ims.ImsProfileFeignService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.profile.ProfilePageView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import jakarta.annotation.security.PermitAll;

@SpringComponent
@RouteScope
@Route(value = "edyra-studio/profile", layout = EdyraStudioMainLayout.class)
@PermitAll
public class StudioProfilePageView extends ProfilePageView implements HasDynamicTitle {

    public StudioProfilePageView(ImsProfileFeignService profileService) {
        super(profileService);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.nav.profile");
    }
}
