package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherAbsenceServiceApi;
import eu.isygoit.dto.data.TeacherAbsenceRequestDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog.TeacherAbsenceReviewDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/teacher-absence-requests", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TeacherAbsenceReviewView extends ManagementVerticalView implements HasDynamicTitle {

    private final TeacherAbsenceServiceApi service;
    private final Paragraph pendingCount = new Paragraph();

    public TeacherAbsenceReviewView(TeacherAbsenceServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");

        eu.isygoit.ui.common.component.PageHeader title =
                new eu.isygoit.ui.common.component.PageHeader("teacher.absence.review.title", "teacher.absence.review.subtitle");
        Button openQueue = new Button(I18n.t("teacher.absence.review.open"),
                event -> new TeacherAbsenceReviewDialog(this.service));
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
        return I18n.t("teacher.absence.review.title");
    }

    private void refreshPendingCount() {
        try {
            ResponseEntity<List<TeacherAbsenceRequestDto>> response = service.pending();
            int count = response.getBody() == null ? 0 : response.getBody().size();
            pendingCount.setText(I18n.t("teacher.absence.review.pending-count", count));
        } catch (RuntimeException exception) {
            log.error("Unable to load pending teacher absence requests", exception);
            Notification.show(I18n.t("teacher.absence.error"), 4000, Notification.Position.BOTTOM_END);
        }
    }
}
