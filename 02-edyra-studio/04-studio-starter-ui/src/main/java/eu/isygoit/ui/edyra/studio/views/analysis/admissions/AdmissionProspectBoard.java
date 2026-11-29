package eu.isygoit.ui.edyra.studio.views.analysis.admissions;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dnd.DragSource;
import com.vaadin.flow.component.dnd.DropEffect;
import com.vaadin.flow.component.dnd.DropTarget;
import com.vaadin.flow.component.dnd.EffectAllowed;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumProspectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Kanban board of the admission prospects: one column per pipeline stage (request, visit, application) for the open
 * prospects, then a "converted" and a "lost" column for the closed ones. A converted prospect continues on the
 * enrollment board.
 *
 * <p>An open prospect is dragged onto a later stage, onto "converted" (once the offer is confirmed) or onto
 * "lost". While it is dragged the columns it may go to light up and the others are dimmed; a drop on a column the
 * pipeline does not allow is refused with a message. The board never changes anything itself: it hands the
 * request to the view, which opens the usual dialog (stage, student to convert to, lost reason), and a card only
 * moves when the view reloads the board after the change. Each open card also has a "move forward" button, the
 * way to do the same without dragging (keyboard, touch). Closed prospects cannot be dragged.
 *
 * <p><b>Style.</b> The board reuses the {@code kanban__*} class names of the enrollment board; this class only sets
 * class names. UI thread only.
 */
@CssImport("./styles/scss/enrollment-board.scss")
public class AdmissionProspectBoard extends Div {

    private final AdmissionLookups lookups;
    private final BiConsumer<AdmissionProspectMinDto, IEnumAdmissionStage.Types> onMoveToStage;
    private final Consumer<AdmissionProspectMinDto> onConvert;
    private final Consumer<AdmissionProspectMinDto> onLose;
    private final Consumer<AdmissionProspectMinDto> onOpen;
    private final Consumer<AdmissionProspectMinDto> onChangeStage;

    private final Map<IEnumAdmissionStage.Types, Column> stageColumns = new EnumMap<>(IEnumAdmissionStage.Types.class);
    private final Map<IEnumProspectStatus.Types, Column> outcomeColumns = new EnumMap<>(IEnumProspectStatus.Types.class);
    private Span pipelineCount;
    private Span closedCount;

    /**
     * @param onMoveToStage called with the prospect and the stage it was dropped on (a later stage)
     * @param onConvert     called when a prospect was dropped on "converted"
     * @param onLose        called when a prospect was dropped on "lost"
     * @param onOpen        called when a card is clicked
     * @param onChangeStage called when the "move forward" button of a card is clicked
     */
    public AdmissionProspectBoard(AdmissionLookups lookups,
                                  BiConsumer<AdmissionProspectMinDto, IEnumAdmissionStage.Types> onMoveToStage,
                                  Consumer<AdmissionProspectMinDto> onConvert,
                                  Consumer<AdmissionProspectMinDto> onLose,
                                  Consumer<AdmissionProspectMinDto> onOpen,
                                  Consumer<AdmissionProspectMinDto> onChangeStage) {
        this.lookups = lookups;
        this.onMoveToStage = onMoveToStage;
        this.onConvert = onConvert;
        this.onLose = onLose;
        this.onOpen = onOpen;
        this.onChangeStage = onChangeStage;
        addClassName("kanban");
        getElement().setAttribute("role", "list");
        getElement().setAttribute("aria-label", I18n.t("admission.prospect.view.title"));
        buildLanes();
    }

    private static String stageTone(IEnumAdmissionStage.Types stage) {
        return switch (stage) {
            case REQUEST -> "neutral";
            case VISIT -> "info";
            case APPLICATION -> "warning";
        };
    }

    private static String outcomeTone(IEnumProspectStatus.Types status) {
        return status == IEnumProspectStatus.Types.CONVERTED ? "success" : "danger";
    }

    private static boolean isOpen(AdmissionProspectMinDto prospect) {
        return prospect.getStatus() == IEnumProspectStatus.Types.OPEN;
    }

    private static Component metaItem(VaadinIcon icon, String text) {
        Div item = new Div(icon.create(), new Span(text));
        item.addClassName("kanban__meta-item");
        return item;
    }

    /**
     * Replaces the cards: an open prospect goes to the column of its stage, a closed one to its outcome column.
     */
    public void setProspects(List<AdmissionProspectMinDto> prospects) {
        stageColumns.values().forEach(Column::clear);
        outcomeColumns.values().forEach(Column::clear);
        if (prospects != null) {
            for (AdmissionProspectMinDto prospect : prospects) {
                if (isOpen(prospect) && prospect.getCurrentStage() != null) {
                    stageColumns.get(prospect.getCurrentStage()).add(prospect);
                } else if (outcomeColumns.containsKey(prospect.getStatus())) {
                    outcomeColumns.get(prospect.getStatus()).add(prospect);
                }
            }
        }
        stageColumns.values().forEach(Column::refresh);
        outcomeColumns.values().forEach(Column::refresh);
        pipelineCount.setText(String.valueOf(stageColumns.values().stream().mapToInt(Column::size).sum()));
        closedCount.setText(String.valueOf(outcomeColumns.values().stream().mapToInt(Column::size).sum()));
    }

    private void buildLanes() {
        Div pipelineRow = new Div();
        pipelineCount = lane("admission", I18n.t("admission.board.lane.PIPELINE"), pipelineRow);
        for (IEnumAdmissionStage.Types stage : IEnumAdmissionStage.Types.values()) {
            stageColumns.put(stage, addColumn(pipelineRow, I18n.t("admission.stage." + stage.name()), stageTone(stage),
                    prospect -> isOpen(prospect) && IEnumAdmissionStage.canTransition(prospect.getCurrentStage(), stage),
                    prospect -> onMoveToStage.accept(prospect, stage)));
        }

        Div closedRow = new Div();
        closedCount = lane("closed", I18n.t("admission.board.lane.CLOSED"), closedRow);
        outcomeColumns.put(IEnumProspectStatus.Types.CONVERTED, addColumn(closedRow,
                I18n.t("admission.prospect.status.CONVERTED"), outcomeTone(IEnumProspectStatus.Types.CONVERTED),
                prospect -> isOpen(prospect) && IEnumAdmissionStage.canConvert(prospect.getCurrentStage()),
                onConvert));
        outcomeColumns.put(IEnumProspectStatus.Types.LOST, addColumn(closedRow,
                I18n.t("admission.prospect.status.LOST"), outcomeTone(IEnumProspectStatus.Types.LOST),
                AdmissionProspectBoard::isOpen, onLose));
    }

    private Column addColumn(Div row, String name, String tone, Predicate<AdmissionProspectMinDto> accepts,
                             Consumer<AdmissionProspectMinDto> onDrop) {
        Column column = new Column(name, tone, accepts, onDrop);
        row.add(column);
        return column;
    }

    /**
     * Adds a lane with its header and the given column row to the board; returns the count badge of the header.
     */
    private Span lane(String laneClass, String titleText, Div row) {
        Div lane = new Div();
        lane.addClassNames("kanban__lane", "kanban__lane--" + laneClass);
        Span dot = new Span();
        dot.addClassName("kanban__lane-dot");
        Span title = new Span(titleText);
        title.addClassName("kanban__lane-title");
        Span count = new Span("0");
        count.addClassName("kanban__lane-count");
        Div header = new Div(dot, title, count);
        header.addClassName("kanban__lane-header");
        row.addClassName("kanban__columns");
        lane.add(header, row);
        add(lane);
        return count;
    }

    /**
     * While a card is dragged: columns it may go to are lit, the others dimmed.
     */
    private void markTargets(AdmissionProspectMinDto dragged) {
        // the column the card comes from stays neutral, like on the enrollment board
        Column own = columnOf(dragged);
        allColumns().forEach(column -> column.markTarget(column == own ? null : column.accepts.test(dragged)));
    }

    private Column columnOf(AdmissionProspectMinDto prospect) {
        return isOpen(prospect) && prospect.getCurrentStage() != null
                ? stageColumns.get(prospect.getCurrentStage()) : outcomeColumns.get(prospect.getStatus());
    }

    private void clearTargets() {
        allColumns().forEach(column -> column.markTarget(null));
    }

    private List<Column> allColumns() {
        List<Column> all = new ArrayList<>(stageColumns.values());
        all.addAll(outcomeColumns.values());
        return all;
    }

    private Component card(AdmissionProspectMinDto prospect) {
        boolean open = isOpen(prospect);
        Div card = new Div();
        String tone = open && prospect.getCurrentStage() != null ? stageTone(prospect.getCurrentStage())
                : outcomeTone(prospect.getStatus());
        card.addClassNames("kanban__card", "kanban__card--" + tone);
        card.getElement().setAttribute("role", "listitem");
        card.getElement().setAttribute("tabindex", "0");

        String name = prospect.getFullName() == null || prospect.getFullName().isBlank() ? "-" : prospect.getFullName();
        Avatar avatar = new Avatar(name);
        avatar.addClassName("kanban__avatar");
        Span title = new Span(name);
        title.addClassName("kanban__card-title");
        title.getElement().setAttribute("title", name);
        Span subtitle = new Span(prospect.getCohort() == null ? "" : prospect.getCohort());
        subtitle.addClassName("kanban__card-subtitle");
        Div identity = new Div(title, subtitle);
        identity.addClassName("kanban__card-identity");
        Div top = new Div(avatar, identity);
        top.addClassName("kanban__card-top");
        if (open && !IEnumAdmissionStage.nextStages(prospect.getCurrentStage()).isEmpty()) {
            Button forward = new Button(VaadinIcon.ARROW_FORWARD.create(), event -> onChangeStage.accept(prospect));
            forward.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
            forward.addClassName("kanban__card-action");
            forward.setTooltipText(I18n.t("admission.prospect.card.stage.tooltip"));
            forward.setAriaLabel(I18n.t("admission.prospect.card.stage.tooltip"));
            // a click on the button must not open the file behind it
            forward.getElement().executeJs("this.addEventListener('click', e => e.stopPropagation());");
            top.add(forward);
        }

        Div tags = new Div();
        tags.addClassName("kanban__card-tags");
        if (prospect.getSource() != null && !prospect.getSource().isBlank()) {
            tags.add(StudioEnumTag.ofLabel(prospect.getSource(), "UNKNOWN"));
        }
        if (prospect.getCampaign() != null && !prospect.getCampaign().isBlank()) {
            tags.add(StudioEnumTag.ofLabel(prospect.getCampaign(), "UNKNOWN"));
        }

        if (prospect.getGroupId() != null) {
            tags.add(StudioEnumTag.ofLabel(lookups.groupLabel(prospect.getGroupId()), "UNKNOWN"));
        }

        Div meta = new Div();
        meta.addClassName("kanban__card-meta");
        if (prospect.getOwner() != null) {
            meta.add(metaItem(VaadinIcon.USER_STAR, lookups.staffLabel(prospect.getOwner())));
        }
        if (prospect.getNextFollowUpDate() != null && open) {
            meta.add(metaItem(VaadinIcon.CLOCK,
                    BidiLtr.wrap(LocaleAwareDateFormat.format(prospect.getNextFollowUpDate()))));
        }
        if (prospect.getContactEmail() != null) {
            meta.add(metaItem(VaadinIcon.ENVELOPE, prospect.getContactEmail()));
        }

        card.add(top);
        if (tags.getComponentCount() > 0) {
            card.add(tags);
        }
        if (meta.getComponentCount() > 0) {
            card.add(meta);
        }
        card.addClickListener(event -> onOpen.accept(prospect));

        if (open) {
            DragSource<Div> source = DragSource.create(card);
            source.setDragData(prospect);
            source.setEffectAllowed(EffectAllowed.MOVE);
            source.addDragStartListener(event -> {
                card.addClassName("kanban__card--dragging");
                markTargets(prospect);
            });
            source.addDragEndListener(event -> {
                card.removeClassName("kanban__card--dragging");
                clearTargets();
            });
        }
        return card;
    }

    // ── Column ───────────────────────────────────────────────────────────────

    private final class Column extends Div {

        private final String name;
        private final Predicate<AdmissionProspectMinDto> accepts;
        private final Consumer<AdmissionProspectMinDto> onDrop;
        private final Div body = new Div();
        private final Span count = new Span("0");
        private final List<AdmissionProspectMinDto> items = new ArrayList<>();

        /**
         * @param accepts whether an open prospect may be dropped here
         * @param onDrop  what to do with an accepted drop
         */
        Column(String name, String tone, Predicate<AdmissionProspectMinDto> accepts,
               Consumer<AdmissionProspectMinDto> onDrop) {
            this.name = name;
            this.accepts = accepts;
            this.onDrop = onDrop;
            addClassNames("kanban__column", "kanban__column--" + tone);
            Span title = new Span(name);
            title.addClassName("kanban__column-name");
            title.getElement().setAttribute("title", name);
            count.addClassName("kanban__count");
            Div header = new Div(title, count);
            header.addClassName("kanban__column-header");
            body.addClassName("kanban__column-body");
            add(header, body);

            DropTarget<Div> target = DropTarget.create(body);
            target.setDropEffect(DropEffect.MOVE);
            target.addDropListener(event -> event.getDragData().ifPresent(data -> {
                if (data instanceof AdmissionProspectMinDto prospect) {
                    drop(prospect);
                }
            }));
            // the "dragged over" highlight is toggled in the browser: no server round trip per mouse move
            body.getElement().executeJs(
                    "const column = this.parentElement;"
                            + "this.addEventListener('dragenter', () => column.classList.add('kanban__column--over'));"
                            + "this.addEventListener('dragleave', e => {"
                            + "  if (!this.contains(e.relatedTarget)) column.classList.remove('kanban__column--over'); });"
                            + "this.addEventListener('drop', () => column.classList.remove('kanban__column--over'));");
        }

        int size() {
            return items.size();
        }

        void clear() {
            items.clear();
            body.removeAll();
        }

        void add(AdmissionProspectMinDto prospect) {
            items.add(prospect);
            body.add(card(prospect));
        }

        /**
         * Updates the count and shows the placeholder of an empty column.
         */
        void refresh() {
            count.setText(String.valueOf(items.size()));
            if (items.isEmpty()) {
                Div empty = new Div(VaadinIcon.DOWNLOAD_ALT.create(),
                        new Span(I18n.t("admission.board.column.empty")));
                empty.addClassName("kanban__empty");
                body.add(empty);
            }
        }

        /**
         * {@code true} lit as a possible target, {@code false} dimmed, {@code null} neutral.
         */
        void markTarget(Boolean possible) {
            setClassName("kanban__column--possible", Boolean.TRUE.equals(possible));
            setClassName("kanban__column--blocked", Boolean.FALSE.equals(possible));
            removeClassName("kanban__column--over");
        }

        private void drop(AdmissionProspectMinDto prospect) {
            removeClassName("kanban__column--over");
            if (items.contains(prospect)) {
                return;
            }
            if (!accepts.test(prospect)) {
                AppNotifications.warning(I18n.t("admission.board.move.notAllowed", prospect.getFullName(), name));
                return;
            }
            onDrop.accept(prospect);
        }
    }
}
