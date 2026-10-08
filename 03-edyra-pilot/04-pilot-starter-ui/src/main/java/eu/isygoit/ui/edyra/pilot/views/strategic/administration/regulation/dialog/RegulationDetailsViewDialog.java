package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Read-only view of a regulation — hero card, sectioned details,
 * and dedicated code blocks for VALUE / SCRIPT payloads.
 */
public class RegulationDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final RegulationDto dto;

    public RegulationDetailsViewDialog(RegulationDto dto) {
        super(I18n.t("regulation.dialog.details.title", safeText(dto.getKey())));
        this.dto = dto;
        setWidth("780px");
        setMaxWidth("94%");
        setResizable(true);
        buildContent();
    }

    // ==================================================================
    // Root layout
    // ==================================================================

    private static String formatDate(LocalDate d) {
        return d != null ? d.format(DATE_FMT) : "—";
    }

    // ==================================================================
    // Hero — key, active chip, category / mode / scope chips
    // ==================================================================

    private static String safeText(String value) {
        return value != null && !value.isBlank() ? value : "—";
    }

    private void buildContent() {
        VerticalLayout identity = new VerticalLayout(
                buildHero(),
                buildSection(
                        I18n.t("regulation.section.identity"),
                        VaadinIcon.INFO_CIRCLE,
                        buildIdentificationGrid()));
        identity.setPadding(false);
        identity.setSpacing(true);
        identity.setWidthFull();
        identity.addClassName("regulation-details");
        addTab(I18n.t("regulation.section.identity"), identity);

        addTab(I18n.t("regulation.section.scope"),
                buildSection(
                        I18n.t("regulation.section.scope"),
                        VaadinIcon.CROSSHAIRS,
                        buildScopeGrid()));

        addTab(I18n.t("regulation.section.value"),
                buildSection(
                        I18n.t("regulation.section.value"),
                        VaadinIcon.TEXT_LABEL,
                        buildValueGrid()));
        addTab(I18n.t("regulation.section.script"),
                buildSection(
                        I18n.t("regulation.section.script"),
                        VaadinIcon.CODE,
                        buildScriptGrid()));

        addTab(I18n.t("regulation.section.description"),
                buildSection(
                        I18n.t("regulation.section.description"),
                        VaadinIcon.FILE_TEXT,
                        buildDescriptionGrid()));
        addTab("Audit", buildAuditSection());
    }

    // ==================================================================
    // Section builder
    // ==================================================================

    private Component buildHero() {
        Div hero = new Div();
        hero.addClassName("regulation-details__hero");

        HorizontalLayout headerRow = new HorizontalLayout();
        headerRow.setWidthFull();
        headerRow.setAlignItems(FlexComponent.Alignment.CENTER);
        headerRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        Span keySpan = new Span(safeText(dto.getKey()));
        keySpan.addClassName("regulation-details__key");

        headerRow.add(keySpan, buildActiveChip());

        HorizontalLayout chipRow = new HorizontalLayout();
        chipRow.setSpacing(true);
        chipRow.setPadding(false);
        chipRow.addClassName(

                "edyra-strategic-administration-regulation-dialog-regulation-details-view-dialog-chip-row-f0298ab");

        if (dto.getCategory() != null) {
            chipRow.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    dto.getCategory(), "regulation.category"));
        }
        if (dto.getMode() != null) {
            chipRow.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    dto.getMode(), "regulation.mode"));
        }
        if (isValueMode() && dto.getValueType() != null) {
            chipRow.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    dto.getValueType(), "regulation.valueType"));
        }
        if (isScriptMode() && dto.getScriptLanguage() != null) {
            chipRow.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    dto.getScriptLanguage(), "regulation.scriptLanguage"));
        }
        if (dto.getScopeType() != null) {
            HorizontalLayout scopeTag = new HorizontalLayout();
            scopeTag.setAlignItems(FlexComponent.Alignment.CENTER);
            scopeTag.setSpacing(true);
            scopeTag.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    dto.getScopeType(), "regulation.scopeType"));
            if (dto.getScopeRef() != null && !dto.getScopeRef().isBlank()) {
                scopeTag.add(new Span("· " + dto.getScopeRef()));
            }
            chipRow.add(scopeTag);
        }

        hero.add(headerRow, chipRow);
        return hero;
    }

    // ==================================================================
    // Identification
    // ==================================================================

    private Span buildActiveChip() {
        boolean active = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                active ? I18n.t("common.active") : I18n.t("common.inactive"),
                active ? "ACTIVE" : "INACTIVE");
    }

    // ==================================================================
    // VALUE payload
    // ==================================================================

    private Component buildSection(String title, VaadinIcon icon, Component body) {
        Div section = new Div();
        section.addClassName("regulation-details__section");

        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("regulation-details__section-header");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.addClassName("regulation-details__section-icon");

        H4 titleComp = new H4(title);
        titleComp.addClassName(LumoUtility.Margin.NONE);
        titleComp.addClassName("regulation-details__section-title");

        header.add(ic, titleComp);
        section.add(header, body);
        return section;
    }

    // ==================================================================
    // SCRIPT payload
    // ==================================================================

    private Component buildIdentificationGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE,
                "Code", safeText(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.KEY,
                I18n.t("regulation.field.key"),
                safeText(dto.getKey()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.TAG,
                I18n.t("regulation.field.category"), dto.getCategory(), null);
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.COG,
                I18n.t("regulation.field.mode"), dto.getMode(), null);
        return grid;
    }

    private Component buildScopeGrid() {
        Div grid = createDetailGrid();
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.CROSSHAIRS,
                I18n.t("regulation.field.scopeType"), dto.getScopeType(), null);
        addFieldToGrid(grid, VaadinIcon.LOCATION_ARROW,
                I18n.t("regulation.field.scopeRef"),
                safeText(dto.getScopeRef()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR,
                I18n.t("regulation.field.effectiveFrom"),
                formatDate(dto.getEffectiveFrom()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR,
                I18n.t("regulation.field.effectiveTo"),
                dto.getEffectiveTo() != null ? formatDate(dto.getEffectiveTo()) : "∞");
        return grid;
    }

    // ==================================================================
    // Description
    // ==================================================================

    private Component buildValueGrid() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);
        layout.setWidthFull();

        Div meta = createDetailGrid();
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(meta, VaadinIcon.TEXT_LABEL,
                I18n.t("regulation.field.valueType"), dto.getValueType(), null);
        layout.add(meta);

        layout.add(buildCodeBlock(dto.getValue(), "regulation-details__code--value"));
        return layout;
    }

    // ==================================================================
    // Reusable widgets
    // ==================================================================

    private Component buildScriptGrid() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);
        layout.setWidthFull();

        Div meta = createDetailGrid();
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(meta, VaadinIcon.FILE_CODE,
                I18n.t("regulation.field.scriptLanguage"), dto.getScriptLanguage(), null);
        addFieldToGrid(meta, VaadinIcon.SIGN_IN,
                I18n.t("regulation.field.inputType"),
                safeText(dto.getInputType()));
        addFieldToGrid(meta, VaadinIcon.SIGN_OUT,
                I18n.t("regulation.field.outputType"),
                safeText(dto.getOutputType()));
        addFieldToGrid(meta, VaadinIcon.HASH,
                I18n.t("regulation.field.scriptHash"),
                safeText(dto.getScriptHash()));
        layout.add(meta);

        // Dedicated copy row below the grid (needs a Component, not a String)
        if (dto.getScriptHash() != null && !dto.getScriptHash().isBlank()) {
            layout.add(buildCopyHashRow());
        }

        layout.add(buildCodeBlock(dto.getScript(), "regulation-details__code--script"));
        return layout;
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    /**
     * Copy row beneath the grid: label + monospace hash + copy button.
     * Returns a {@link Component} for {@code layout.add(...)} — never
     * routed through {@code addFieldToGrid(...)}, which only accepts strings.
     */
    private Component buildCopyHashRow() {
        String hash = dto.getScriptHash();

        Span label = new Span(I18n.t("regulation.field.scriptHash") + ":");
        label.addClassName("regulation-details__hash-label");

        Span value = new Span(hash);
        value.addClassName("regulation-details__hash");
        value.getElement().setAttribute("title", hash);

        Button copy = new Button(VaadinIcon.COPY.create());
        copy.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        copy.getElement().setAttribute("title", I18n.t("common.copy"));
        copy.addClickListener(e -> {
            copy.getElement().executeJs("navigator.clipboard.writeText($0)", hash);
            Notification.show(I18n.t("common.copied"), 2000,
                    Notification.Position.BOTTOM_END);
        });

        HorizontalLayout row = new HorizontalLayout(label, value, copy);
        row.setPadding(false);
        row.setSpacing(true);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.addClassName("regulation-details__hash-row");
        row.expand(value);
        return row;
    }

    private Component buildDescriptionGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.FILE_TEXT,
                I18n.t("regulation.field.description"),
                safeText(dto.getDescription()));
        return grid;
    }

    private Component buildAuditSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, "Created At",
                dto.getCreateDate() != null ? dto.getCreateDate().toString() : "—");
        addFieldToGrid(grid, VaadinIcon.USER, "Created By", safeText(dto.getCreatedBy()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, "Updated At",
                dto.getUpdateDate() != null ? dto.getUpdateDate().toString() : "—");
        addFieldToGrid(grid, VaadinIcon.USER, "Updated By", safeText(dto.getUpdatedBy()));
        return buildSection("Audit", VaadinIcon.CALENDAR_CLOCK, grid);
    }

    private Component buildCodeBlock(String content, String variantClass) {
        Pre pre = new Pre();
        pre.addClassName("regulation-details__code");
        pre.addClassName(variantClass);
        pre.setText(content != null && !content.isBlank() ? content : "—");
        return pre;
    }

    private boolean isValueMode() {
        return dto.getMode() != null && "VALUE".equals(dto.getMode().name());
    }

    private boolean isScriptMode() {
        return dto.getMode() != null && "SCRIPT".equals(dto.getMode().name());
    }
}