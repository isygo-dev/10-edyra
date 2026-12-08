package eu.isygoit.ui.edyra.pilot.views.schoollife.attendance;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionRequestDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/attendance-corrections", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TeacherAttendanceCorrectionReviewView extends ManagementVerticalView implements HasDynamicTitle {

    private final TeacherAttendanceServiceApi service;
    private final Paragraph pendingCount = new Paragraph();

    public TeacherAttendanceCorrectionReviewView(TeacherAttendanceServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");

        eu.isygoit.ui.common.component.PageHeader title =
                new eu.isygoit.ui.common.component.PageHeader("attendance.correction.review.title", "attendance.correction.review.subtitle");
        Button openQueue = new Button(I18n.t("attendance.correction.review.open"),
                event -> new TeacherAttendanceCorrectionReviewDialog(this.service, this::refreshPendingCount));
        VerticalLayout panel = new VerticalLayout(pendingCount, openQueue);
        panel.setPadding(false);
        panel.addClassName("admin-panel");
        openQueue.setIcon(com.vaadin.flow.component.icon.VaadinIcon.LIST_SELECT.create());
        openQueue.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);
        pendingCount.addClassName("panel__empty__description");
        add(title, panel);
        refreshPendingCount();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("attendance.correction.review.title");
    }

    private void refreshPendingCount() {
        try {
            ResponseEntity<List<TeacherAttendanceCorrectionRequestDto>> response =
                    service.getPendingAttendanceCorrections();
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException("Pilot returned an unsuccessful response");
            }
            int count = response.getBody() == null ? 0 : response.getBody().size();
            pendingCount.setText(I18n.t("attendance.correction.review.pending-count", count));
        } catch (RuntimeException exception) {
            log.error("Unable to load pending attendance corrections", exception);
            Notification.show(I18n.t("attendance.correction.review.error"),
                    4000, Notification.Position.BOTTOM_END);
        }
    }
}
