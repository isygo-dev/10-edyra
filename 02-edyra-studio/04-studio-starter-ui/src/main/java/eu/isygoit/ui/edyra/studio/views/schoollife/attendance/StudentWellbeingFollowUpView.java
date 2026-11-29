package eu.isygoit.ui.edyra.studio.views.schoollife.attendance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.StudentWellbeingFollowUpServiceApi;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.enums.IEnumFollowUpPolicyState;
import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import eu.isygoit.enums.IEnumWellbeingFollowUpType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.FloatingRefreshButton;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.component.StatCard;
import eu.isygoit.ui.common.component.StatCardGrid;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/wellbeing-follow-ups", layout = EdyraStudioMainLayout.class)
@PermitAll
public class StudentWellbeingFollowUpView extends ManagementVerticalView implements HasDynamicTitle {

    private final StudentWellbeingFollowUpServiceApi service;
    private final DatePicker from = new DatePicker(I18n.t("wellbeing.followup.from"));
    private final DatePicker to = new DatePicker(I18n.t("wellbeing.followup.to"));
    private final TextField classCode = new TextField(I18n.t("wellbeing.followup.class"));
    private final TextField caseClassCode = new TextField(I18n.t("wellbeing.followup.class"));
    private final ComboBox<IEnumAttendanceStatus.Types> attendanceStatus =
            new ComboBox<>(I18n.t("wellbeing.followup.attendance.status"));
    private final ComboBox<IEnumWellbeingFollowUpStatus.Types> caseStatus =
            new ComboBox<>(I18n.t("wellbeing.followup.case.status"));
    private final Grid<AttendanceFollowUpPolicyDto> policyGrid = new Grid<>();
    private final Grid<RepeatedAttendanceAlertDto> alertGrid = new Grid<>();
    private final eu.isygoit.ui.common.component.GridPager<RepeatedAttendanceAlertDto> alertGridPager =
            new eu.isygoit.ui.common.component.GridPager<>(alertGrid);
    private final Grid<WellbeingFollowUpDto> caseGrid = new Grid<>();
    private final eu.isygoit.ui.common.component.GridPager<WellbeingFollowUpDto> caseGridPager =
            new eu.isygoit.ui.common.component.GridPager<>(caseGrid);
    private final Span policyMessage = new Span();
    private final StatCard policyStats = new StatCard(
            VaadinIcon.CHECK, StatCard.Variant.NEUTRAL,
            I18n.t("wellbeing.followup.policy.title"), "—");
    private final StatCard alertStats = new StatCard(
            VaadinIcon.WARNING, StatCard.Variant.WARNING,
            I18n.t("wellbeing.followup.alerts.title"), "—");
    private final StatCard caseStats = new StatCard(
            VaadinIcon.LIST, StatCard.Variant.PRIMARY,
            I18n.t("wellbeing.followup.cases.title"), "—");
    private final StatCardGrid stats = new StatCardGrid(policyStats, alertStats, caseStats);

    @Autowired
    public StudentWellbeingFollowUpView(StudentWellbeingFollowUpServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("wellbeing-followup-view");

        PageHeader header = new PageHeader("wellbeing.followup.title", "wellbeing.followup.subtitle");
        add(header, stats);
        add(buildPolicySection());
        add(buildAlertSection());
        add(buildCaseSection());
        add(new FloatingRefreshButton(() -> {
            loadPolicies();
            searchRepetitions();
            searchCases();
        }));
        loadPolicies();
        searchRepetitions();
        searchCases();
    }

    private VerticalLayout buildPolicySection() {
        IntegerField window = integerField("wellbeing.followup.window.days");
        IntegerField absenceThreshold = integerField("wellbeing.followup.absence.threshold");
        IntegerField lateThreshold = integerField("wellbeing.followup.late.threshold");
        IntegerField absenceEscalation = integerField("wellbeing.followup.absence.escalation");
        IntegerField lateEscalation = integerField("wellbeing.followup.late.escalation");
        Button create = new Button(I18n.t("wellbeing.followup.policy.create"), event -> {
            if (!validPolicy(window, absenceThreshold, lateThreshold, absenceEscalation, lateEscalation)) {
                notifyError(I18n.t("wellbeing.followup.policy.invalid"));
                return;
            }
            AttendanceFollowUpPolicyDto request = AttendanceFollowUpPolicyDto.builder()
                    .windowDays(window.getValue())
                    .absenceThreshold(absenceThreshold.getValue())
                    .lateThreshold(lateThreshold.getValue())
                    .absenceEscalationThreshold(absenceEscalation.getValue())
                    .lateEscalationThreshold(lateEscalation.getValue())
                    .build();
            runMutation(() -> service.createPolicy(request), this::loadPolicies);
        });
        HorizontalLayout form = new HorizontalLayout(window, absenceThreshold, lateThreshold,
                absenceEscalation, lateEscalation, create);
        form.setWidthFull();
        form.setAlignItems(Alignment.END);
        policyGrid.addColumn(AttendanceFollowUpPolicyDto::getRevision)
                .setHeader(I18n.t("wellbeing.followup.policy.revision")).setAutoWidth(true);
        policyGrid.addColumn(item -> item.getState() == null ? "" : item.getState().name())
                .setHeader(I18n.t("wellbeing.followup.policy.state")).setAutoWidth(true);
        policyGrid.addColumn(AttendanceFollowUpPolicyDto::getWindowDays)
                .setHeader(I18n.t("wellbeing.followup.window.days")).setAutoWidth(true);
        policyGrid.addColumn(AttendanceFollowUpPolicyDto::getAbsenceThreshold)
                .setHeader(I18n.t("wellbeing.followup.absence.threshold")).setAutoWidth(true);
        policyGrid.addColumn(AttendanceFollowUpPolicyDto::getLateThreshold)
                .setHeader(I18n.t("wellbeing.followup.late.threshold")).setAutoWidth(true);
        policyGrid.addComponentColumn(this::policyActions)
                .setHeader(I18n.t("wellbeing.followup.actions")).setAutoWidth(true);
        VerticalLayout section = new VerticalLayout(
                sectionHeader("wellbeing.followup.policy.title"), policyMessage, form, policyGrid);
        section.setPadding(false);
        section.setWidthFull();
        section.addClassName("admin-section");
        section.addClassName("wellbeing-followup-section");
        return section;
    }

    private Component policyActions(AttendanceFollowUpPolicyDto policy) {
        Button action;
        if (policy.getState() == IEnumFollowUpPolicyState.Types.DRAFT
                || policy.getState() == IEnumFollowUpPolicyState.Types.REJECTED) {
            action = new Button(I18n.t("wellbeing.followup.policy.submit"),
                    event -> runMutation(() -> service.submitPolicy(policy.getId()), this::loadPolicies));
        } else if (policy.getState() == IEnumFollowUpPolicyState.Types.PENDING_APPROVAL) {
            action = new Button(I18n.t("wellbeing.followup.policy.approve"),
                    event -> runMutation(() -> service.approvePolicy(policy.getId()), this::loadPolicies));
        } else {
            return new Span();
        }
        return action;
    }

    private VerticalLayout buildAlertSection() {
        from.setValue(LocalDate.now().minusDays(29));
        to.setValue(LocalDate.now());
        classCode.setClearButtonVisible(true);
        caseClassCode.setClearButtonVisible(true);
        attendanceStatus.setItems(IEnumAttendanceStatus.Types.values());
        attendanceStatus.setItemLabelGenerator(value -> I18n.t("attendance.status." + value.name()));
        caseStatus.setItems(IEnumWellbeingFollowUpStatus.Types.values());
        caseStatus.setItemLabelGenerator(value -> I18n.t("wellbeing.followup.status." + value.name()));
        FilterBar filters = new FilterBar();
        from.addClassName("filter-control");
        to.addClassName("filter-control");
        classCode.addClassName("filter-control");
        attendanceStatus.addClassName("filter-control");
        filters.addControl(from, from::clear);
        filters.addControl(to, to::clear);
        filters.addControl(classCode, classCode::clear);
        filters.addControl(attendanceStatus, attendanceStatus::clear);
        filters.setOnRefresh(this::searchRepetitions);
        filters.setOnClear(() -> {
            from.setValue(LocalDate.now().minusDays(29));
            to.setValue(LocalDate.now());
            searchRepetitions();
        });
        alertGrid.addColumn(RepeatedAttendanceAlertDto::getStudentCode)
                .setHeader(I18n.t("attendance.field.student")).setAutoWidth(true);
        alertGrid.addColumn(RepeatedAttendanceAlertDto::getClassCode)
                .setHeader(I18n.t("wellbeing.followup.class")).setAutoWidth(true);
        alertGrid.addColumn(item -> item.getAttendanceStatus() == null ? ""
                        : I18n.t("attendance.status." + item.getAttendanceStatus().name()))
                .setHeader(I18n.t("wellbeing.followup.attendance.status")).setAutoWidth(true);
        alertGrid.addColumn(RepeatedAttendanceAlertDto::getOccurrenceCount)
                .setHeader(I18n.t("wellbeing.followup.occurrences")).setAutoWidth(true);
        alertGrid.addColumn(item -> item.getPeriodStart() + " – " + item.getPeriodEnd())
                .setHeader(I18n.t("wellbeing.followup.period")).setAutoWidth(true);
        alertGrid.addColumn(item -> item.isEscalated()
                        ? I18n.t("wellbeing.followup.priority.escalated")
                        : item.isRepeated() ? I18n.t("wellbeing.followup.priority.repeated")
                        : I18n.t("wellbeing.followup.priority.monitor"))
                .setHeader(I18n.t("wellbeing.followup.priority")).setAutoWidth(true);
        alertGrid.addComponentColumn(this::createCaseButton)
                .setHeader(I18n.t("wellbeing.followup.actions")).setAutoWidth(true);
        alertGrid.setWidthFull();
        VerticalLayout section = new VerticalLayout(
                sectionHeader("wellbeing.followup.alerts.title"), filters, alertGrid);
        section.setPadding(false);
        section.setWidthFull();
        section.addClassName("admin-section");
        section.addClassName("wellbeing-followup-section");
        return section;
    }

    private VerticalLayout buildCaseSection() {
        FilterBar filters = new FilterBar();
        caseClassCode.addClassName("filter-control");
        caseStatus.addClassName("filter-control");
        filters.addControl(caseClassCode, caseClassCode::clear);
        filters.addControl(caseStatus, caseStatus::clear);
        filters.setOnRefresh(this::searchCases);
        filters.setOnClear(this::searchCases);
        caseGrid.addColumn(WellbeingFollowUpDto::getStudentCode)
                .setHeader(I18n.t("attendance.field.student")).setAutoWidth(true);
        caseGrid.addColumn(WellbeingFollowUpDto::getClassCode)
                .setHeader(I18n.t("wellbeing.followup.class")).setAutoWidth(true);
        caseGrid.addColumn(item -> item.getStatus() == null ? ""
                        : I18n.t("wellbeing.followup.status." + item.getStatus().name()))
                .setHeader(I18n.t("wellbeing.followup.case.status")).setAutoWidth(true);
        caseGrid.addColumn(WellbeingFollowUpDto::getResponsible)
                .setHeader(I18n.t("wellbeing.followup.responsible")).setAutoWidth(true);
        caseGrid.addColumn(WellbeingFollowUpDto::getDueDate)
                .setHeader(I18n.t("wellbeing.followup.due.date")).setAutoWidth(true);
        caseGrid.addComponentColumn(item -> new Button(I18n.t("wellbeing.followup.open"),
                        event -> openCaseDialog(item)))
                .setHeader(I18n.t("wellbeing.followup.actions")).setAutoWidth(true);
        caseGrid.setWidthFull();
        VerticalLayout section = new VerticalLayout(
                sectionHeader("wellbeing.followup.cases.title"), filters, caseGrid);
        section.setPadding(false);
        section.setWidthFull();
        section.addClassName("admin-section");
        section.addClassName("wellbeing-followup-section");
        return section;
    }

    private Div sectionHeader(String titleKey) {
        Div header = new Div(new H3(I18n.t(titleKey)));
        header.addClassName("admin-section__header");
        return header;
    }

    private Button createCaseButton(RepeatedAttendanceAlertDto alert) {
        Button button = new Button(I18n.t("wellbeing.followup.create.case"),
                event -> openCreateCaseDialog(alert));
        button.setEnabled(alert.isRepeated()
                && alert.getAttendanceStatus() != IEnumAttendanceStatus.Types.EXCUSED);
        return button;
    }

    private void searchRepetitions() {
        if (from.getValue() == null || to.getValue() == null || from.getValue().isAfter(to.getValue())) {
            alertGridPager.setItems(List.of());
            alertStats.setValue("—");
            notifyError(I18n.t("wellbeing.followup.period.invalid"));
            return;
        }
        try {
            ResponseEntity<List<RepeatedAttendanceAlertDto>> response = service.searchRepetitions(
                    from.getValue(), to.getValue(), classCode.getValue(),
                    attendanceStatus.getValue());
            List<RepeatedAttendanceAlertDto> alerts = requireBody(response);
            alertGridPager.setItems(alerts);
            alertStats.setValue(Integer.toString(alerts.size()));
        } catch (Exception exception) {
            alertGridPager.setItems(List.of());
            alertStats.setValue("—");
            log.warn("Cannot refresh repeated-attendance search", exception);
            notifyLoadError();
        }
    }

    private void searchCases() {
        try {
            ResponseEntity<List<WellbeingFollowUpDto>> response = service.searchCases(
                    null, null, caseClassCode.getValue(), caseStatus.getValue());
            List<WellbeingFollowUpDto> cases = requireBody(response);
            caseGridPager.setItems(cases);
            caseStats.setValue(Integer.toString(cases.size()));
        } catch (Exception exception) {
            caseGridPager.setItems(List.of());
            caseStats.setValue("—");
            log.warn("Cannot refresh wellbeing follow-up cases", exception);
            notifyLoadError();
        }
    }

    private void loadPolicies() {
        try {
            List<AttendanceFollowUpPolicyDto> policies = requireBody(service.listPolicies());
            policyGrid.setItems(policies);
            policyStats.setValue(Integer.toString(policies.size()));
            boolean approved = policies.stream()
                    .anyMatch(policy -> policy.getState() == IEnumFollowUpPolicyState.Types.APPROVED);
            policyMessage.setText(approved ? "" : I18n.t("wellbeing.followup.policy.required"));
        } catch (Exception exception) {
            policyGrid.setItems(List.of());
            policyStats.setValue("—");
            log.warn("Cannot refresh attendance follow-up policies", exception);
            notifyLoadError();
        }
    }

    private void openCreateCaseDialog(RepeatedAttendanceAlertDto alert) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("wellbeing.followup.create.case"));
        TextField responsible = new TextField(I18n.t("wellbeing.followup.responsible"));
        DatePicker dueDate = new DatePicker(I18n.t("wellbeing.followup.due.date"));
        dueDate.setValue(LocalDate.now().plusDays(7));
        Button save = new Button(I18n.t("wellbeing.followup.save"), event -> {
            if (responsible.getValue() == null || responsible.getValue().isBlank() || dueDate.getValue() == null) {
                notifyError(I18n.t("wellbeing.followup.case.required"));
                return;
            }
            WellbeingFollowUpCreateDto request = WellbeingFollowUpCreateDto.builder()
                    .studentCode(alert.getStudentCode())
                    .classCode(alert.getClassCode())
                    .type(alert.getAttendanceStatus() == IEnumAttendanceStatus.Types.ABSENT
                            ? IEnumWellbeingFollowUpType.Types.ABSENCE
                            : IEnumWellbeingFollowUpType.Types.LATE)
                    .periodStart(alert.getPeriodStart())
                    .periodEnd(alert.getPeriodEnd())
                    .occurrenceCount(alert.getOccurrenceCount())
                    .responsible(responsible.getValue())
                    .dueDate(dueDate.getValue())
                    .build();
            runMutation(() -> service.createCase(request), () -> {
                dialog.close();
                searchCases();
            });
        });
        dialog.add(new VerticalLayout(responsible, dueDate));
        dialog.getFooter().add(new Button(I18n.t("wellbeing.followup.cancel"), event -> dialog.close()), save);
        dialog.open();
    }

    private void openCaseDialog(WellbeingFollowUpDto followUp) {
        Dialog dialog = new Dialog();
        dialog.setWidth("min(700px, 95vw)");
        dialog.setHeaderTitle(I18n.t("wellbeing.followup.case.title"));
        TextField responsible = new TextField(I18n.t("wellbeing.followup.responsible"));
        responsible.setValue(followUp.getResponsible() == null ? "" : followUp.getResponsible());
        DatePicker dueDate = new DatePicker(I18n.t("wellbeing.followup.due.date"));
        dueDate.setValue(followUp.getDueDate());
        ComboBox<IEnumWellbeingFollowUpStatus.Types> status =
                new ComboBox<>(I18n.t("wellbeing.followup.case.status"));
        status.setItems(IEnumWellbeingFollowUpStatus.Types.OPEN,
                IEnumWellbeingFollowUpStatus.Types.IN_PROGRESS);
        status.setItemLabelGenerator(value -> I18n.t("wellbeing.followup.status." + value.name()));
        status.setValue(followUp.getStatus() == IEnumWellbeingFollowUpStatus.Types.RESOLVED
                ? null : followUp.getStatus());
        TextArea actionText = new TextArea(I18n.t("wellbeing.followup.action"));
        actionText.setWidthFull();
        TextArea resolutionNotes = new TextArea(I18n.t("wellbeing.followup.resolution"));
        resolutionNotes.setWidthFull();
        VerticalLayout history = new VerticalLayout();
        history.setPadding(false);
        if (followUp.getActions() != null) {
            followUp.getActions().forEach(action -> history.add(new Span(
                    action.getActionAt() + " — " + action.getPerformedBy() + ": " + action.getActionText())));
        }
        VerticalLayout content = new VerticalLayout(
                new Span(I18n.t("attendance.field.student") + ": " + followUp.getStudentCode()),
                responsible, dueDate, status,
                new H3(I18n.t("wellbeing.followup.action.history")), history, actionText, resolutionNotes);
        content.setPadding(false);
        Button save = new Button(I18n.t("wellbeing.followup.save"), event -> {
            if (responsible.getValue().isBlank() || dueDate.getValue() == null || status.getValue() == null) {
                notifyError(I18n.t("wellbeing.followup.case.required"));
                return;
            }
            WellbeingFollowUpUpdateDto update = WellbeingFollowUpUpdateDto.builder()
                    .responsible(responsible.getValue())
                    .dueDate(dueDate.getValue())
                    .status(status.getValue())
                    .build();
            runMutation(() -> service.updateCase(followUp.getId(), update), () -> {
                dialog.close();
                searchCases();
            });
        });
        Button addAction = new Button(I18n.t("wellbeing.followup.add.action"), event -> {
            if (actionText.getValue().isBlank()) {
                notifyError(I18n.t("wellbeing.followup.action.required"));
                return;
            }
            runMutation(() -> service.addAction(followUp.getId(),
                            WellbeingFollowUpActionCreateDto.builder().actionText(actionText.getValue()).build()),
                    () -> {
                        dialog.close();
                        searchCases();
                    });
        });
        Button resolve = new Button(I18n.t("wellbeing.followup.resolve"), event -> {
            if (resolutionNotes.getValue().isBlank()) {
                notifyError(I18n.t("wellbeing.followup.resolution.required"));
                return;
            }
            runMutation(() -> service.resolveCase(followUp.getId(),
                            WellbeingFollowUpResolveDto.builder().resolutionNotes(resolutionNotes.getValue()).build()),
                    () -> {
                        dialog.close();
                        searchCases();
                    });
        });
        boolean resolved = followUp.getStatus() == IEnumWellbeingFollowUpStatus.Types.RESOLVED;
        responsible.setReadOnly(resolved);
        dueDate.setReadOnly(resolved);
        status.setReadOnly(resolved);
        actionText.setReadOnly(resolved);
        resolutionNotes.setReadOnly(resolved);
        save.setEnabled(!resolved);
        addAction.setEnabled(!resolved);
        resolve.setEnabled(!resolved);
        if (resolved) {
            content.add(new Span(I18n.t("wellbeing.followup.resolution") + ": "
                    + followUp.getResolutionNotes()));
        }
        dialog.add(content);
        dialog.getFooter().add(new Button(I18n.t("wellbeing.followup.cancel"), event -> dialog.close()),
                save, addAction, resolve);
        dialog.open();
    }

    private IntegerField integerField(String key) {
        IntegerField field = new IntegerField(I18n.t(key));
        field.setMin(1);
        field.setStepButtonsVisible(true);
        field.setWidth("12em");
        return field;
    }

    private boolean validPolicy(IntegerField window, IntegerField absence, IntegerField late,
                                IntegerField absenceEscalation, IntegerField lateEscalation) {
        return window.getValue() != null && window.getValue() <= 365
                && absence.getValue() != null && late.getValue() != null
                && absenceEscalation.getValue() != null && absenceEscalation.getValue() >= absence.getValue()
                && lateEscalation.getValue() != null && lateEscalation.getValue() >= late.getValue();
    }

    private <T> T requireBody(ResponseEntity<T> response) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("The service returned no usable data");
        }
        return response.getBody();
    }

    private <T> void runMutation(Supplier<ResponseEntity<T>> request, Runnable onSuccess) {
        try {
            requireBody(request.get());
            Notification.show(I18n.t("wellbeing.followup.saved"), 3000,
                    Notification.Position.BOTTOM_END);
            onSuccess.run();
        } catch (Exception exception) {
            log.warn("Cannot complete wellbeing follow-up operation", exception);
            notifyError(I18n.t("wellbeing.followup.operation.error"));
        }
    }

    private void notifyLoadError() {
        notifyError(I18n.t("wellbeing.followup.load.error"));
    }

    private void notifyError(String message) {
        Notification.show(message, 5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("wellbeing.followup.title");
    }
}
