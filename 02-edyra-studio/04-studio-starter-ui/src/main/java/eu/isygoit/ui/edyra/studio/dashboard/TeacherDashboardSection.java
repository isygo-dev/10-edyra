package eu.isygoit.ui.edyra.studio.dashboard;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.shared.Registration;
import com.vaadin.flow.shared.communication.PushMode;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.ui.edyra.studio.context.TeacherContextResult;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;

/**
 * The cards of the teacher dashboard. They only appear once the signed-in user is known to be a linked, active teacher
 * (otherwise the teacher context panel already explains why there is nothing to show), and each card loads on its own.
 *
 * <p>New cards (attendance to take, diary to fill, marks pending...) are added here as their workflows exist; a card
 * must never show data it does not have.
 */
public class TeacherDashboardSection extends FlexLayout {

    private final TeacherContextHolder contextHolder;
    private final TeacherScheduleServiceApi scheduleService;
    private Registration contextRegistration;
    private boolean built;

    public TeacherDashboardSection(TeacherContextHolder contextHolder, TeacherScheduleServiceApi scheduleService) {
        this.contextHolder = contextHolder;
        this.scheduleService = scheduleService;
        setWidthFull();
        setFlexWrap(FlexWrap.WRAP);
        getStyle().set("gap", "var(--lumo-space-m)");
        addClassNames("dashboard-grid", "studio-dashboard-grid");
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        UI ui = event.getUI();
        ui.getPushConfiguration().setPushMode(PushMode.AUTOMATIC);
        contextRegistration = contextHolder.addResultListener(result -> ui.access(() -> updateCards(result)));
        TeacherContextResult current = contextHolder.current();
        if (current != null) {
            updateCards(current);
        } else {
            contextHolder.load();
        }
    }

    @Override
    protected void onDetach(DetachEvent event) {
        if (contextRegistration != null) {
            contextRegistration.remove();
            contextRegistration = null;
        }
        super.onDetach(event);
    }

    private void updateCards(TeacherContextResult result) {
        if (!isAttached()) {
            return;
        }
        if (!result.isLinked()) {
            removeAll();
            built = false;
            return;
        }
        if (!built) {
            built = true;
            TeacherKpiRow kpis = new TeacherKpiRow(scheduleService);
            kpis.getElement().getStyle().set("flex", "1 1 100%");
            add(kpis);
            addCard(new TodayLessonsCard(scheduleService));
            addCard(new UpcomingEventsCard(scheduleService));
        }
    }

    private void addCard(com.vaadin.flow.component.Component card) {
        card.getElement().getStyle().set("flex", "1 1 340px");
        add(card);
    }
}
