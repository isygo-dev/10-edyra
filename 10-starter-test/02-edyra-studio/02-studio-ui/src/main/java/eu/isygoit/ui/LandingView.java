package eu.isygoit.ui;

import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.router.Route;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.landing.BaseLandingView;
import jakarta.annotation.security.PermitAll;

import java.util.List;

/**
 * Landing page implementation that provides the modules displayed by
 * {@link BaseLandingView}.
 *
 * <p>Each invocation of {@link #getModules()} creates a fresh ModuleInfo
 * and a fresh Vaadin component. This is important because Vaadin components
 * must never be shared between different UIs or component trees.</p>
 *
 * <p>Place custom images under:
 * {@code src/main/resources/META-INF/resources/icons/}</p>
 */
@Route("landing")
@PermitAll
public class LandingView extends BaseLandingView {

    @Override
    protected List<ModuleInfo> getModules() {
        /*
         * BaseLandingView calls getModules() from its constructor.
         * Therefore, do not read subclass instance fields here.
         *
         * A new Image and ModuleInfo are created for each invocation.
         */
        return List.of(
                new ModuleInfo(
                        "EDYRA Studio",
                        "edyra-studio",
                        createModuleImage("icons/edyra-studio.svg", "EDYRA Studio")
                )

                // Example with a Vaadin built-in icon:
                // new ModuleInfo("Another module", "another-module",
                //         VaadinIcon.CUBE.create())
        );
    }

    @Override
    public String getPageTitle() {
        return I18n.t("common.landing.page.title");
    }
}
