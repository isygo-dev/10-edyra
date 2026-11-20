package eu.isygoit.ui.edyra.pilot;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.component.page.Viewport;
import com.vaadin.flow.server.PWA;

@PWA(
        name = "Edyra Pilot",
        shortName = "Edyra",
        description = "Edyra Pilot application",
        themeColor = "#1676f3",
        backgroundColor = "#ffffff",
        iconPath = "icons/icon-512.png",
        offlinePath = "offline.html"
)
@Viewport("width=device-width, initial-scale=1.0")
@Push
public class EdyraPilotAppShell implements AppShellConfigurator {
}
