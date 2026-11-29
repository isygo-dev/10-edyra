package eu.isygoit.ui.edyra.studio.views.strategy.administration.regulation.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.dialog.DialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.time.LocalDate;

/**
 * Read-only view of a {@link RegulationDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} and the server-computed
 * {@code scriptHash} are read-only. A hero summarises key, status and enum
 * chips; VALUE and SCRIPT payloads get dedicated code blocks.
 */
public class RegulationDetailsViewDialog extends StudioDetailsDialog {

    private final RegulationDto dto;

    public RegulationDetailsViewDialog(RegulationDto dto) {
        super(I18n.t("regulation.dialog.details.title", dash(dto.getKey())));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_L);
        buildContent();
    }

    /* ══════════════════════════════════════════════════════════════
     * Content
     * ══════════════════════════════════════════════════════════════ */

    private static String formatDate(LocalDate date) {
        return date != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(date)) : "-";
    }

    /* ══════════════════════════════════════════════════════════════
     * Hero: key, active chip, category / mode / scope chips
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        VerticalLayout identity = StudioDialogLayout.stack();
        identity.add(buildHero(),
                createSection(I18n.t("regulation.section.identity"), buildIdentificationGrid()));
        addTab(I18n.t("regulation.section.identity"), identity);

        addTab(I18n.t("regulation.section.scope"),
                createSection(I18n.t("regulation.section.scope"), buildScopeGrid()));
        addTab(I18n.t("regulation.section.value"),
                createSection(I18n.t("regulation.section.value"), buildValueBlock()));
        addTab(I18n.t("regulation.section.script"),
                createSection(I18n.t("regulation.section.script"), buildScriptBlock()));
        addTab(I18n.t("regulation.section.description"),
                createSection(I18n.t("regulation.section.description"), buildDescriptionGrid()));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private Component buildHero() {
        VerticalLayout hero = new VerticalLayout();
        hero.setPadding(false);
        hero.setSpacing(true);
        hero.setWidthFull();
        hero.addClassName(DialogLayout.CLASS_HERO);

        Span keySpan = new Span(dash(dto.getKey()));
        keySpan.addClassName(DialogLayout.CLASS_HERO_TITLE);

        HorizontalLayout headerRow = new HorizontalLayout(keySpan, buildActiveChip());
        headerRow.setWidthFull();
        headerRow.setAlignItems(FlexComponent.Alignment.CENTER);
        headerRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        HorizontalLayout chipRow = new HorizontalLayout();
        chipRow.setSpacing(true);
        chipRow.setPadding(false);

        if (dto.getCategory() != null) {
            chipRow.add(StudioEnumTag.of(dto.getCategory(), "regulation.category"));
        }
        if (dto.getMode() != null) {
            chipRow.add(StudioEnumTag.of(dto.getMode(), "regulation.mode"));
        }
        if (isValueMode() && dto.getValueType() != null) {
            chipRow.add(StudioEnumTag.of(dto.getValueType(), "regulation.valueType"));
        }
        if (isScriptMode() && dto.getScriptLanguage() != null) {
            chipRow.add(StudioEnumTag.of(dto.getScriptLanguage(), "regulation.scriptLanguage"));
        }
        if (dto.getScopeType() != null) {
            HorizontalLayout scopeTag = new HorizontalLayout();
            scopeTag.setAlignItems(FlexComponent.Alignment.CENTER);
            scopeTag.setSpacing(true);
            scopeTag.add(StudioEnumTag.of(dto.getScopeType(), "regulation.scopeType"));
            if (dto.getScopeRef() != null && !dto.getScopeRef().isBlank()) {
                scopeTag.add(new Span("· " + dto.getScopeRef()));
            }
            chipRow.add(scopeTag);
        }

        hero.add(headerRow, chipRow);
        return hero;
    }

    /* ══════════════════════════════════════════════════════════════
     * Identification, scope, description
     * ══════════════════════════════════════════════════════════════ */

    private Span buildActiveChip() {
        boolean active = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        return StudioEnumTag.ofLabel(
                active ? I18n.t("common.active") : I18n.t("common.inactive"),
                active ? "ACTIVE" : "INACTIVE");
    }

    private Component buildIdentificationGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("regulation.field.code"), dash(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.KEY, I18n.t("regulation.field.key"), dash(dto.getKey()));
        StudioEnumTag.addDetailField(grid, VaadinIcon.TAG,
                I18n.t("regulation.field.category"), dto.getCategory(), "regulation.category");
        StudioEnumTag.addDetailField(grid, VaadinIcon.COG,
                I18n.t("regulation.field.mode"), dto.getMode(), "regulation.mode");
        return grid;
    }

    private Component buildScopeGrid() {
        Div grid = createDetailGrid();
        StudioEnumTag.addDetailField(grid, VaadinIcon.CROSSHAIRS,
                I18n.t("regulation.field.scopeType"), dto.getScopeType(), "regulation.scopeType");
        addFieldToGrid(grid, VaadinIcon.LOCATION_ARROW,
                I18n.t("regulation.field.scopeRef"), dash(dto.getScopeRef()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR,
                I18n.t("regulation.field.effectiveFrom"), formatDate(dto.getEffectiveFrom()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR,
                I18n.t("regulation.field.effectiveTo"),
                dto.getEffectiveTo() != null ? formatDate(dto.getEffectiveTo()) : "∞");
        return grid;
    }

    /* ══════════════════════════════════════════════════════════════
     * VALUE / SCRIPT payloads
     * ══════════════════════════════════════════════════════════════ */

    private Component buildDescriptionGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.FILE_TEXT,
                I18n.t("regulation.field.description"), dash(dto.getDescription()));
        return grid;
    }

    private Component buildValueBlock() {
        VerticalLayout layout = StudioDialogLayout.stack();

        Div meta = createDetailGrid();
        StudioEnumTag.addDetailField(meta, VaadinIcon.TEXT_LABEL,
                I18n.t("regulation.field.valueType"), dto.getValueType(), "regulation.valueType");
        layout.add(meta);

        layout.add(buildCodeBlock(dto.getValue(), "regulation-details__code--value"));
        return layout;
    }

    private Component buildScriptBlock() {
        VerticalLayout layout = StudioDialogLayout.stack();

        Div meta = createDetailGrid();
        StudioEnumTag.addDetailField(meta, VaadinIcon.FILE_CODE,
                I18n.t("regulation.field.scriptLanguage"), dto.getScriptLanguage(), "regulation.scriptLanguage");
        addFieldToGrid(meta, VaadinIcon.SIGN_IN,
                I18n.t("regulation.field.inputType"), dash(dto.getInputType()));
        addFieldToGrid(meta, VaadinIcon.SIGN_OUT,
                I18n.t("regulation.field.outputType"), dash(dto.getOutputType()));
        addFieldToGrid(meta, VaadinIcon.HASH,
                I18n.t("regulation.field.scriptHash"), dash(dto.getScriptHash()));
        layout.add(meta);

        // Dedicated copy row below the grid (needs a Component, not a String)
        if (dto.getScriptHash() != null && !dto.getScriptHash().isBlank()) {
            layout.add(buildCopyHashRow());
        }

        layout.add(buildCodeBlock(dto.getScript(), "regulation-details__code--script"));
        return layout;
    }

    /**
     * Copy row beneath the grid: label + monospace hash + copy button.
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
            Notification.show(I18n.t("common.copied"), 2000, Notification.Position.BOTTOM_END);
        });

        HorizontalLayout row = new HorizontalLayout(label, value, copy);
        row.setPadding(false);
        row.setSpacing(true);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.addClassName("regulation-details__hash-row");
        row.expand(value);
        return row;
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private Component buildCodeBlock(String content, String variantClass) {
        Pre pre = new Pre();
        pre.addClassName("regulation-details__code");
        pre.addClassName(variantClass);
        pre.setText(content != null && !content.isBlank() ? content : "-");
        return pre;
    }

    private boolean isValueMode() {
        return dto.getMode() == IEnumRegulationMode.Types.VALUE;
    }

    private boolean isScriptMode() {
        return dto.getMode() == IEnumRegulationMode.Types.SCRIPT;
    }
}
