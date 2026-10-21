package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.IntegerField;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Small helper dialog that builds an iCalendar RRULE string (RFC 5545) and
 * hands it back to the caller via a {@link Consumer}.
 *
 * <p>Supported subset:
 * <ul>
 *   <li>{@code FREQ} = DAILY / WEEKLY / MONTHLY / YEARLY</li>
 *   <li>{@code INTERVAL} = every N periods</li>
 *   <li>{@code BYDAY} = one or more weekday codes (WEEKLY only)</li>
 *   <li>{@code BYMONTHDAY} = day of month (MONTHLY only)</li>
 *   <li>end condition: never / {@code COUNT=n} / {@code UNTIL=yyyyMMddTHHmmss}</li>
 * </ul>
 *
 * <p>Anything the user cannot build with these controls (e.g. {@code BYSETPOS},
 * complex {@code BYDAY} patterns) can still be typed directly in the target
 * field — this dialog is a helper, not a restriction.
 */
public class RecurrenceRuleBuilderDialog extends PilotActionDialog {

    private static final DateTimeFormatter UNTIL_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

    private static final String MODE_NEVER = "NEVER";
    private static final String MODE_COUNT = "COUNT";
    private static final String MODE_UNTIL = "UNTIL";

    private static final String[] DAY_CODES = {"MO", "TU", "WE", "TH", "FR", "SA", "SU"};

    private final Consumer<String> onRuleBuilt;

    /* widgets */
    private final ComboBox<String> freqCombo =
            new ComboBox<>(I18n.t("calendar.recurrence.builder.freq"));
    private final IntegerField intervalField =
            new IntegerField(I18n.t("calendar.recurrence.builder.interval"));
    private final Map<String, Checkbox> dayChecks = new LinkedHashMap<>();
    private final IntegerField dayOfMonthField =
            new IntegerField(I18n.t("calendar.recurrence.builder.monthly.dayOfMonth"));
    private final RadioButtonGroup<String> endModeGroup = new RadioButtonGroup<>();
    private final IntegerField countField =
            new IntegerField(I18n.t("calendar.recurrence.builder.count"));
    private final DatePicker untilPicker =
            new DatePicker(I18n.t("calendar.recurrence.builder.until"));
    private final Span previewSpan = new Span();

    /* sections whose visibility depends on FREQ / end mode */
    private VerticalLayout weeklyBox;
    private VerticalLayout monthlyBox;
    private VerticalLayout countBox;
    private VerticalLayout untilBox;

    public RecurrenceRuleBuilderDialog(String initialRule, Consumer<String> onRuleBuilt) {
        super(I18n.t("calendar.recurrence.builder.title"), () -> { /* no-op */ });
        this.onRuleBuilt = onRuleBuilt;

        setOkButtonText(I18n.t("calendar.recurrence.builder.apply"));
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);
        buildForm();
        parseExisting(initialRule);
        refreshVisibility();
        refreshPreview();
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    private void buildForm() {
        VerticalLayout root = PilotDialogLayout.stack();

        /* ── FREQ + INTERVAL ─────────────────────────────────────── */
        freqCombo.setItems("DAILY", "WEEKLY", "MONTHLY", "YEARLY");
        freqCombo.setItemLabelGenerator(code ->
                I18n.t("calendar.recurrence.builder.freq." + code));
        freqCombo.setValue("WEEKLY");
        freqCombo.setWidthFull();
        freqCombo.addValueChangeListener(e -> {
            refreshVisibility();
            refreshPreview();
        });

        intervalField.setMin(1);
        intervalField.setValue(1);
        intervalField.setStepButtonsVisible(true);
        intervalField.setWidthFull();
        intervalField.addValueChangeListener(e -> refreshPreview());

        FormLayout top = PilotDialogLayout.responsiveForm();
        top.add(freqCombo, intervalField);
        root.add(top);

        /* ── Weekly ─────────────────────────────────────────────── */
        weeklyBox = new VerticalLayout();
        weeklyBox.setPadding(false);
        weeklyBox.setSpacing(true);

        Span daysLabel = new Span(I18n.t("calendar.recurrence.builder.weekly.days"));
        daysLabel.getStyle().set("font-weight", "600");

        HorizontalLayout daysRow = new HorizontalLayout();
        daysRow.setPadding(false);
        daysRow.setSpacing(true);
        daysRow.getStyle().set("flex-wrap", "wrap");
        for (String day : DAY_CODES) {
            Checkbox cb = new Checkbox(I18n.t("calendar.recurrence.builder.day." + day));
            cb.addValueChangeListener(e -> refreshPreview());
            dayChecks.put(day, cb);
            daysRow.add(cb);
        }
        weeklyBox.add(daysLabel, daysRow);
        root.add(weeklyBox);

        /* ── Monthly ────────────────────────────────────────────── */
        monthlyBox = new VerticalLayout();
        monthlyBox.setPadding(false);
        monthlyBox.setSpacing(true);
        dayOfMonthField.setMin(1);
        dayOfMonthField.setMax(31);
        dayOfMonthField.setStepButtonsVisible(true);
        dayOfMonthField.setWidthFull();
        dayOfMonthField.addValueChangeListener(e -> refreshPreview());
        monthlyBox.add(dayOfMonthField);
        root.add(monthlyBox);

        /* ── End condition ──────────────────────────────────────── */
        endModeGroup.setLabel(I18n.t("calendar.recurrence.builder.end"));
        endModeGroup.setItems(MODE_NEVER, MODE_COUNT, MODE_UNTIL);
        endModeGroup.setItemLabelGenerator(m ->
                I18n.t("calendar.recurrence.builder.end." + m));
        endModeGroup.setValue(MODE_NEVER);
        endModeGroup.addValueChangeListener(e -> {
            refreshVisibility();
            refreshPreview();
        });
        root.add(endModeGroup);

        countBox = new VerticalLayout();
        countBox.setPadding(false);
        countField.setMin(1);
        countField.setStepButtonsVisible(true);
        countField.setWidthFull();
        countField.addValueChangeListener(e -> refreshPreview());
        countBox.add(countField);
        root.add(countBox);

        untilBox = new VerticalLayout();
        untilBox.setPadding(false);
        MaskedDatePicker.applyMask(untilPicker);
        untilPicker.setWidthFull();
        untilPicker.addValueChangeListener(e -> refreshPreview());
        untilBox.add(untilPicker);
        root.add(untilBox);

        /* ── Preview ────────────────────────────────────────────── */
        Span previewLabel = new Span(I18n.t("calendar.recurrence.builder.preview"));
        previewLabel.getStyle().set("font-weight", "600");

        previewSpan.getStyle()
                .set("font-family", "monospace")
                .set("padding", "0.5rem 0.75rem")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("display", "block")
                .set("word-break", "break-all")
                .set("font-size", "var(--lumo-font-size-s)");

        root.add(previewLabel, previewSpan);

        /* ── Clear button ───────────────────────────────────────── */
        Button clearBtn = new Button(I18n.t("calendar.recurrence.builder.clear"),
                VaadinIcon.TRASH.create());
        clearBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        clearBtn.addClickListener(e -> {
            onRuleBuilt.accept("");
            close();
        });

        HorizontalLayout footer = new HorizontalLayout(clearBtn);
        footer.setWidthFull();
        footer.setPadding(false);
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        root.add(footer);

        add(root);
    }

    private void refreshVisibility() {
        String freq = freqCombo.getValue();
        weeklyBox.setVisible("WEEKLY".equals(freq));
        monthlyBox.setVisible("MONTHLY".equals(freq));

        String mode = endModeGroup.getValue();
        countBox.setVisible(MODE_COUNT.equals(mode));
        untilBox.setVisible(MODE_UNTIL.equals(mode));
    }

    private void refreshPreview() {
        previewSpan.setText(buildRule());
    }

    /* ══════════════════════════════════════════════════════════════
     * Rule assembly
     * ══════════════════════════════════════════════════════════════ */

    private String buildRule() {
        String freq = freqCombo.getValue();
        if (freq == null || freq.isBlank()) return "";

        StringBuilder sb = new StringBuilder("FREQ=").append(freq);

        Integer interval = intervalField.getValue();
        if (interval != null && interval > 1) {
            sb.append(";INTERVAL=").append(interval);
        }

        if ("WEEKLY".equals(freq)) {
            Set<String> selected = new LinkedHashSet<>();
            for (Map.Entry<String, Checkbox> e : dayChecks.entrySet()) {
                if (Boolean.TRUE.equals(e.getValue().getValue())) {
                    selected.add(e.getKey());
                }
            }
            if (!selected.isEmpty()) {
                sb.append(";BYDAY=").append(String.join(",", selected));
            }
        } else if ("MONTHLY".equals(freq)) {
            Integer dom = dayOfMonthField.getValue();
            if (dom != null && dom >= 1 && dom <= 31) {
                sb.append(";BYMONTHDAY=").append(dom);
            }
        }

        String mode = endModeGroup.getValue();
        if (MODE_COUNT.equals(mode)) {
            Integer count = countField.getValue();
            if (count != null && count > 0) {
                sb.append(";COUNT=").append(count);
            }
        } else if (MODE_UNTIL.equals(mode)) {
            LocalDate until = untilPicker.getValue();
            if (until != null) {
                LocalDateTime end = until.atTime(LocalTime.of(23, 59, 59));
                sb.append(";UNTIL=").append(end.format(UNTIL_FMT));
            }
        }

        return sb.toString();
    }

    /* ══════════════════════════════════════════════════════════════
     * Edit flow — parse an existing rule back into the widgets
     * ══════════════════════════════════════════════════════════════ */

    private void parseExisting(String rule) {
        if (rule == null || rule.isBlank()) return;

        for (String part : rule.split(";")) {
            int eq = part.indexOf('=');
            if (eq <= 0) continue;
            String key = part.substring(0, eq).trim().toUpperCase();
            String value = part.substring(eq + 1).trim();

            switch (key) {
                case "FREQ" -> {
                    String v = value.toUpperCase();
                    if (v.equals("DAILY") || v.equals("WEEKLY")
                            || v.equals("MONTHLY") || v.equals("YEARLY")) {
                        freqCombo.setValue(v);
                    }
                }
                case "INTERVAL" -> {
                    try {
                        intervalField.setValue(Integer.parseInt(value));
                    } catch (NumberFormatException ignored) {
                    }
                }
                case "BYDAY" -> {
                    for (String d : value.split(",")) {
                        Checkbox cb = dayChecks.get(d.trim().toUpperCase());
                        if (cb != null) cb.setValue(true);
                    }
                }
                case "BYMONTHDAY" -> {
                    try {
                        dayOfMonthField.setValue(Integer.parseInt(value));
                    } catch (NumberFormatException ignored) {
                    }
                }
                case "COUNT" -> {
                    try {
                        countField.setValue(Integer.parseInt(value));
                        endModeGroup.setValue(MODE_COUNT);
                    } catch (NumberFormatException ignored) {
                    }
                }
                case "UNTIL" -> {
                    try {
                        LocalDate d = LocalDateTime.parse(value, UNTIL_FMT).toLocalDate();
                        untilPicker.setValue(d);
                        endModeGroup.setValue(MODE_UNTIL);
                    } catch (Exception ignored) {
                    }
                }
                default -> { /* unsupported key — user keeps the raw value in the field */ }
            }
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected boolean onOk() {
        String rule = buildRule();
        if (rule.isBlank()) {
            append(I18n.t("calendar.recurrence.builder.error.freq.required"));
            return false;
        }
        if ("WEEKLY".equals(freqCombo.getValue())
                && dayChecks.values().stream()
                .noneMatch(cb -> Boolean.TRUE.equals(cb.getValue()))) {
            append(I18n.t("calendar.recurrence.builder.error.weekly.no.day"));
            return false;
        }
        if (MODE_UNTIL.equals(endModeGroup.getValue()) && untilPicker.getValue() == null) {
            append(I18n.t("calendar.recurrence.builder.error.until.required"));
            return false;
        }
        onRuleBuilt.accept(rule);
        return true;
    }
}