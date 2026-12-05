package eu.isygoit.ui.edyra.studio.views.calendar;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.TeacherScheduleConflictDto;
import eu.isygoit.dto.data.TeacherScheduleConflictOptionsDto;
import eu.isygoit.dto.data.TeacherScheduleConflictRequestDto;
import eu.isygoit.dto.data.TeacherScheduleConflictResultDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
final class TeacherScheduleConflictDialog extends Dialog {

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final TeacherScheduleServiceApi scheduleService;
    private final AtomicLong requestSequence = new AtomicLong();
    private final AtomicLong optionsSequence = new AtomicLong();
    private final ComboBox<IEnumEventCategory.Types> category =
            new ComboBox<>(I18n.t("edyra.studio.calendar.conflicts.category"));
    private final DatePicker date = new DatePicker(I18n.t("edyra.studio.calendar.conflicts.date"));
    private final TimePicker start = new TimePicker(I18n.t("edyra.studio.calendar.conflicts.start"));
    private final TimePicker end = new TimePicker(I18n.t("edyra.studio.calendar.conflicts.end"));
    private final ComboBox<TeacherScheduleConflictOptionsDto.Option> schoolClass =
            new ComboBox<>(I18n.t("edyra.studio.calendar.conflicts.class"));
    private final ComboBox<TeacherScheduleConflictOptionsDto.Option> room =
            new ComboBox<>(I18n.t("edyra.studio.calendar.conflicts.room"));
    private final Button checkButton = new Button(I18n.t("edyra.studio.calendar.conflicts.check"));
    private final Button acceptButton = new Button(I18n.t("edyra.studio.calendar.conflicts.accept"));
    private final TextArea reason = new TextArea(I18n.t("edyra.studio.calendar.conflicts.reason"));
    private final Div status = new Div();
    private final Div optionsStatus = new Div();
    private final Div results = new Div();

    TeacherScheduleConflictDialog(TeacherScheduleServiceApi scheduleService) {
        this.scheduleService = scheduleService;
        setHeaderTitle(I18n.t("edyra.studio.calendar.conflicts.title"));
        setWidth("min(48rem, calc(100vw - 2rem))");

        category.setItems(IEnumEventCategory.Types.values());
        category.setItemLabelGenerator(value -> I18n.t("enum." + value.name()));
        category.setValue(IEnumEventCategory.Types.EXAM);
        category.setWidthFull();
        date.setValue(LocalDate.now());
        date.setWidthFull();
        start.setValue(LocalTime.of(9, 0));
        start.setWidthFull();
        end.setValue(LocalTime.of(10, 0));
        end.setWidthFull();
        schoolClass.setItemLabelGenerator(TeacherScheduleConflictDialog::optionLabel);
        schoolClass.setWidthFull();
        room.setItemLabelGenerator(TeacherScheduleConflictDialog::optionLabel);
        room.setWidthFull();

        checkButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        checkButton.addClickListener(event -> check());
        acceptButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        acceptButton.setVisible(false);
        acceptButton.addClickListener(event -> acceptWarnings());

        reason.setWidthFull();
        reason.setRequiredIndicatorVisible(true);
        reason.setVisible(false);
        status.addClassName("studio-calendar__conflict-status");
        optionsStatus.addClassName("studio-calendar__conflict-options-status");
        results.addClassName("studio-calendar__conflict-results");

        VerticalLayout content = new VerticalLayout(category, date, start, end, optionsStatus,
                schoolClass, room, checkButton, status, results, reason, acceptButton);
        content.setPadding(false);
        content.setSpacing(true);
        content.setWidthFull();
        add(content);

        addAttachListener(this::loadOptions);
        addDetachListener(this::cancelPendingRequests);
        category.addValueChangeListener(event -> clearResult());
        date.addValueChangeListener(event -> clearResult());
        start.addValueChangeListener(event -> clearResult());
        end.addValueChangeListener(event -> clearResult());
        schoolClass.addValueChangeListener(event -> clearResult());
        room.addValueChangeListener(event -> clearResult());
    }

    private static String optionLabel(TeacherScheduleConflictOptionsDto.Option option) {
        if (option == null) {
            return "";
        }
        String name = option.getName() == null || option.getName().isBlank()
                ? option.getCode() : option.getName();
        return name == null || option.getCode() == null || option.getCode().isBlank()
                || name.equalsIgnoreCase(option.getCode())
                ? name : name + " (" + option.getCode() + ")";
    }

    private void loadOptions(AttachEvent event) {
        UI ui = event.getUI();
        long sequence = optionsSequence.incrementAndGet();
        optionsStatus.removeAll();
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        optionsStatus.add(progress, new Span(I18n.t("edyra.studio.calendar.conflicts.loading")));
        ContextAwareAsync.supplyAsync(scheduleService::getMyConflictOptions)
                .whenComplete((response, failure) -> {
                    if (!ui.isAttached()) {
                        return;
                    }
                    ui.access(() -> {
                        if (!isAttached() || sequence != optionsSequence.get()) {
                            return;
                        }
                        if (failure != null || response == null || !response.getStatusCode().is2xxSuccessful()
                                || response.getBody() == null) {
                            optionsStatus.removeAll();
                            optionsStatus.setText(errorMessage(failure));
                            return;
                        }
                        TeacherScheduleConflictOptionsDto options = response.getBody();
                        schoolClass.setItems(options.getClasses());
                        room.setItems(options.getRooms());
                        optionsStatus.removeAll();
                    });
                });
    }

    private void check() {
        clearResult();
        if (date.getValue() == null || start.getValue() == null || end.getValue() == null
                || !start.getValue().isBefore(end.getValue())) {
            showStatus(I18n.t("edyra.studio.calendar.conflicts.invalid-time"), false);
            return;
        }
        if (category.getValue() == IEnumEventCategory.Types.EXAM
                && (schoolClass.getValue() == null || room.getValue() == null)) {
            showStatus(I18n.t("edyra.studio.calendar.conflicts.exam-fields-required"), false);
            return;
        }

        TeacherScheduleConflictRequestDto request = TeacherScheduleConflictRequestDto.builder()
                .date(date.getValue())
                .startTime(start.getValue())
                .endTime(end.getValue())
                .category(category.getValue())
                .classCode(schoolClass.getValue() == null ? null : schoolClass.getValue().getCode())
                .roomCode(room.getValue() == null ? null : room.getValue().getCode())
                .build();
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        long sequence = requestSequence.incrementAndGet();
        checkButton.setEnabled(false);
        status.removeAll();
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        status.add(progress, new Span(I18n.t("edyra.studio.calendar.conflicts.checking")));
        ContextAwareAsync.supplyAsync(() -> scheduleService.checkMyConflicts(request))
                .whenComplete((response, failure) -> {
                    if (!ui.isAttached()) {
                        return;
                    }
                    ui.access(() -> {
                        if (!isAttached() || sequence != requestSequence.get()) {
                            return;
                        }
                        checkButton.setEnabled(true);
                        if (failure != null || response == null || !response.getStatusCode().is2xxSuccessful()
                                || response.getBody() == null) {
                            showError(failure);
                            return;
                        }
                        showResult(response.getBody());
                    });
                });
    }

    private void showResult(TeacherScheduleConflictResultDto result) {
        results.removeAll();
        if (result.isNoConflicts()) {
            showStatus(I18n.t("edyra.studio.calendar.conflicts.none"), true);
            return;
        }
        boolean blocking = !result.isCanProceed();
        showStatus(I18n.t(blocking
                ? "edyra.studio.calendar.conflicts.blocked"
                : "edyra.studio.calendar.conflicts.warnings"), false);
        for (TeacherScheduleConflictDto conflict : result.getConflicts()) {
            Div item = new Div();
            item.addClassName("studio-calendar__conflict");
            item.addClassName(conflict.isBlocking()
                    ? "studio-calendar__conflict--blocking" : "studio-calendar__conflict--warning");
            item.add(new Span(I18n.t("edyra.studio.calendar.conflicts.type." + conflict.getCode())));
            if (conflict.getDescription() != null && !conflict.getDescription().isBlank()) {
                item.add(new Span(conflict.getDescription()));
            }
            if (conflict.getOwner() != null && !conflict.getOwner().isBlank()) {
                item.add(new Span(I18n.t("edyra.studio.calendar.conflicts.owner", conflict.getOwner())));
            }
            if (conflict.getStartTime() != null) {
                String interval = conflict.getStartTime().format(HOUR);
                if (conflict.getEndTime() != null) {
                    interval += " – " + conflict.getEndTime().format(HOUR);
                }
                item.add(new Span(interval));
            }
            results.add(item);
        }
        if (!blocking) {
            reason.setVisible(true);
            acceptButton.setVisible(true);
        }
    }

    private void acceptWarnings() {
        if (reason.getValue() == null || reason.getValue().isBlank()) {
            reason.setInvalid(true);
            reason.setErrorMessage(I18n.t("edyra.studio.calendar.conflicts.reason-required"));
            return;
        }
        reason.setInvalid(false);
        acceptButton.setEnabled(false);
        showStatus(I18n.t("edyra.studio.calendar.conflicts.accepted"), true);
    }

    private void showError(Throwable failure) {
        showStatus(errorMessage(failure), false);
    }

    private String errorMessage(Throwable failure) {
        String reference = UUID.randomUUID().toString().substring(0, 8);
        if (failure != null) {
            log.error("Teacher schedule conflict check failed (reference {})", reference, failure);
        } else {
            log.error("Teacher schedule conflict check returned an unsuccessful response (reference {})", reference);
        }
        return I18n.t("edyra.studio.calendar.conflicts.error", reference);
    }

    private void showStatus(String message, boolean success) {
        status.removeAll();
        status.setText(message);
        status.setClassName("studio-calendar__conflict-status");
        status.addClassName(success
                ? "studio-calendar__conflict-status--success"
                : "studio-calendar__conflict-status--warning");
    }

    private void clearResult() {
        requestSequence.incrementAndGet();
        checkButton.setEnabled(true);
        results.removeAll();
        status.removeAll();
        reason.clear();
        reason.setInvalid(false);
        reason.setVisible(false);
        acceptButton.setVisible(false);
        acceptButton.setEnabled(true);
    }

    private void cancelPendingRequests(DetachEvent event) {
        requestSequence.incrementAndGet();
        optionsSequence.incrementAndGet();
    }
}
