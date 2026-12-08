package eu.isygoit.ui.edyra.studio.context;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.shared.Registration;
import com.vaadin.flow.shared.communication.PushMode;
import eu.isygoit.dto.data.AcademicContextDto;
import eu.isygoit.dto.data.AcademicPeriodContextDto;
import eu.isygoit.dto.data.AcademicYearContextDto;
import eu.isygoit.enums.IEnumAcademicDefaultReason;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.StateView;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.ArrayList;
import java.util.List;

/**
 * School year / period selector shown at the top of every STUDIO page.
 *
 * <p>Picks the year and the period (or the whole year) every screen works in; the choice lives in
 * {@link AcademicContextHolder}. Under the selectors, a note tells the teacher when what they look at is not the
 * present: a past or upcoming period, a closed (read-only) period, or a default that is not "current" (holidays,
 * school year over). Loading, empty (no school year) and unavailable (with retry) states are explicit.
 */
public class AcademicContextBar extends Div {

    /** Period choice: {@code code == null} is "whole year". */
    private record PeriodOption(String code, String label) {
    }

    private final AcademicContextHolder holder;
    private final Select<AcademicYearContextDto> yearSelect = new Select<>();
    private final Select<PeriodOption> periodSelect = new Select<>();
    private final Div badges = new Div();
    private final Div note = new Div();
    private final Div statusSlot = new Div();
    private boolean updating;
    private boolean selectorsInitialized;
    private HorizontalLayout selectors;
    private Registration selectionRegistration;

    public AcademicContextBar(AcademicContextHolder holder) {
        this.holder = holder;
        setWidthFull();
        addClassName("studio-academic-context");
        showLoading();
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        UI ui = event.getUI();
        ui.getPushConfiguration().setPushMode(PushMode.AUTOMATIC);
        selectionRegistration = holder.addSelectionListener(selection -> ui.access(this::renderSelection));
        load(ui, false);
    }

    @Override
    protected void onDetach(DetachEvent event) {
        if (selectionRegistration != null) {
            selectionRegistration.remove();
            selectionRegistration = null;
        }
        super.onDetach(event);
    }

    private void load(UI ui, boolean forceRefresh) {
        showLoading();
        (forceRefresh ? holder.refresh() : holder.load())
                .thenAccept(result -> ui.access(() -> render(ui, result)));
    }

    private void render(UI ui, AcademicContextResult result) {
        removeAll();
        getElement().setAttribute("aria-busy", "false");
        switch (result.status()) {
            case READY -> buildSelectors(result.context());
            case EMPTY -> add(new StateView(StateView.Kind.INFO,
                    "edyra.studio.academic.empty.title", "edyra.studio.academic.empty.message"));
            case UNAVAILABLE -> add(new StateView(StateView.Kind.ERROR,
                    "edyra.studio.academic.unavailable.title", "edyra.studio.academic.unavailable.message")
                    .withDetail(I18n.t("edyra.studio.context.reference", result.reference()))
                    .withRetry(() -> load(ui, true)));
        }
    }

    private void showLoading() {
        removeAll();
        getElement().setAttribute("aria-busy", "true");
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.getElement().setAttribute("aria-label", I18n.t("edyra.studio.academic.loading"));
        add(bar);
    }

    private void buildSelectors(AcademicContextDto dto) {
        yearSelect.setItems(dto.getYears());
        if (!selectorsInitialized) {
            yearSelect.getElement().setAttribute("aria-label", I18n.t("edyra.studio.academic.year"));
            yearSelect.setWidthFull();
            yearSelect.setItemLabelGenerator(y -> y.getName() == null || y.getName().isBlank()
                    ? y.getCode() : y.getName());
            yearSelect.setEmptySelectionAllowed(false);
            yearSelect.addValueChangeListener(e -> {
                if (!updating && e.isFromClient() && e.getValue() != null) {
                    holder.selectYear(e.getValue().getCode());
                }
            });

            periodSelect.getElement().setAttribute("aria-label", I18n.t("edyra.studio.academic.period"));
            periodSelect.setWidthFull();
            periodSelect.setEmptySelectionAllowed(false);
            periodSelect.setItemLabelGenerator(PeriodOption::label);
            periodSelect.addValueChangeListener(e -> {
                AcademicSelection current = holder.selection();
                if (!updating && e.isFromClient() && e.getValue() != null && current != null) {
                    holder.select(current.yearCode(), e.getValue().code());
                }
            });

            badges.addClassName("studio-academic-context__badges");
            note.addClassName("studio-academic-context__note");
            note.getElement().setAttribute("role", "status");

            Button refresh = new Button(I18n.t("edyra.studio.academic.refresh"), VaadinIcon.REFRESH.create(),
                    event -> load(UI.getCurrent(), true));
            refresh.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            refresh.addClassName("studio-academic-context__refresh");
            selectors = new HorizontalLayout(
                    group(VaadinIcon.ACADEMY_CAP, "edyra.studio.academic.year", yearSelect),
                    group(VaadinIcon.CALENDAR, "edyra.studio.academic.period", periodSelect),
                    badges, refresh);
            selectors.setAlignItems(FlexComponent.Alignment.CENTER);
            selectors.setWidthFull();
            selectors.setPadding(false);
            selectors.setSpacing(true);
            selectors.addClassName("studio-academic-context__selectors");
            selectorsInitialized = true;
        }
        add(selectors, note);
        renderSelection();
    }

    /**
     * A selector under its small upper-case label with an icon.
     */
    private static Div group(VaadinIcon icon, String labelKey, Select<?> select) {
        Span label = new Span(I18n.t(labelKey));
        label.addClassName("studio-academic-context__label");
        Div head = new Div(icon.create(), label);
        head.addClassName("studio-academic-context__label-row");
        Div group = new Div(head, select);
        group.addClassName("studio-academic-context__group");
        return group;
    }

    /**
     * The "current / past / upcoming" tag of the selection, meant for the page header; empty until a selection is
     * known.
     */
    public Div statusSlot() {
        return statusSlot;
    }

    private void renderSelection() {
        AcademicSelection selection = holder.selection();
        AcademicContextResult result = holder.current();
        if (selection == null || result == null || result.context() == null || !result.isReady()) {
            return;
        }
        updating = true;
        try {
            yearSelect.setValue(result.context().getYears().stream()
                    .filter(y -> y.getCode().equalsIgnoreCase(selection.yearCode()))
                    .findFirst().orElse(null));
            List<PeriodOption> options = periodOptions(selection.year());
            periodSelect.setItems(options);
            periodSelect.setValue(options.stream()
                    .filter(o -> java.util.Objects.equals(o.code(), selection.periodCode()))
                    .findFirst().orElse(options.get(0)));
        } finally {
            updating = false;
        }
        renderBadgesAndNote(selection, result.context());
    }

    private static List<PeriodOption> periodOptions(AcademicYearContextDto year) {
        List<PeriodOption> options = new ArrayList<>();
        options.add(new PeriodOption(null, I18n.t("edyra.studio.academic.period.whole")));
        if (year.getPeriods() != null) {
            for (AcademicPeriodContextDto p : year.getPeriods()) {
                options.add(new PeriodOption(p.getCode(), p.getName() == null || p.getName().isBlank() ? p.getCode() : p.getName()));
            }
        }
        return options;
    }

    private void renderBadgesAndNote(AcademicSelection selection, AcademicContextDto dto) {
        badges.removeAll();
        note.removeAll();
        note.setVisible(false);

        AcademicSelection.Timing timing = selection.timing(dto.getToday());
        // Colored status tags: the status of the year and of the period, then where the selection sits in time.
        if (selection.year().getStatus() != null) {
            badges.add(StudioEnumTag.ofLabel(I18n.t("edyra.studio.academic.year") + " · "
                            + StudioEnumTag.label(selection.year().getStatus(), "school.year.status"),
                    selection.year().getStatus().name()));
        }
        if (selection.period() != null && selection.period().getStatus() != null) {
            badges.add(StudioEnumTag.ofLabel(I18n.t("edyra.studio.academic.period") + " · "
                            + StudioEnumTag.label(selection.period().getStatus(), "academic.period.status"),
                    selection.period().getStatus().name()));
        }
        statusSlot.removeAll();
        statusSlot.addClassName("studio-page-status");
        switch (timing) {
            case CURRENT -> statusSlot.add(StudioEnumTag.ofLabel(
                    I18n.t("edyra.studio.academic.badge.current"), "ACTIVE"));
            case PAST -> statusSlot.add(StudioEnumTag.ofLabel(
                    I18n.t("edyra.studio.academic.badge.past"), "ARCHIVED"));
            case FUTURE -> statusSlot.add(StudioEnumTag.ofLabel(
                    I18n.t("edyra.studio.academic.badge.upcoming"), "ASSIGNED"));
        }

        List<String> lines = new ArrayList<>();
        String label = selection.label();
        String dates = LocaleAwareDateFormat.format(selection.startDate()) + " - "
                + LocaleAwareDateFormat.format(selection.endDate());
        if (timing == AcademicSelection.Timing.PAST) {
            lines.add(I18n.t("edyra.studio.academic.banner.past", label, dates));
        } else if (timing == AcademicSelection.Timing.FUTURE) {
            lines.add(I18n.t("edyra.studio.academic.banner.future", label, dates));
        }
        if (selection.isClosed()) {
            lines.add(I18n.t("edyra.studio.academic.banner.closed"));
        }
        if (isProposedDefault(selection, dto)) {
            if (dto.getDefaultReason() == IEnumAcademicDefaultReason.Types.UPCOMING) {
                lines.add(I18n.t("edyra.studio.academic.banner.default.upcoming", label));
            } else if (dto.getDefaultReason() == IEnumAcademicDefaultReason.Types.LAST_PAST) {
                lines.add(I18n.t("edyra.studio.academic.banner.default.last", label));
            }
        }
        lines.forEach(line -> note.add(new Div(line)));
        note.setVisible(!lines.isEmpty());
    }

    private static boolean isProposedDefault(AcademicSelection selection, AcademicContextDto dto) {
        return selection.yearCode().equalsIgnoreCase(dto.getDefaultYearCode())
                && java.util.Objects.equals(selection.periodCode(), dto.getDefaultPeriodCode());
    }

}
