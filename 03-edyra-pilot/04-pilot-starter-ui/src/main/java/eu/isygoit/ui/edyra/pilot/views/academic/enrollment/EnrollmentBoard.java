package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dnd.DragSource;
import com.vaadin.flow.component.dnd.DropEffect;
import com.vaadin.flow.component.dnd.DropTarget;
import com.vaadin.flow.component.dnd.EffectAllowed;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Kanban board of the enrollments: one column per status, grouped by phase (admission, registration, attending,
 * closed), each enrollment a compact card. Dragging a card onto another column asks for that status change: while a
 * card is dragged the columns it may go to light up and the others are dimmed, and a drop on a column the workflow
 * does not allow is refused with a message. The board never changes a status itself: it hands the request to
 * {@code onMove}, which opens the usual status dialog (reason, blockers, confirmation), and the card only moves
 * when the view reloads the board after the change. UI thread only.
 */
public class EnrollmentBoard extends Div {

    private static final String DRAG_KEY = "enrollment";

    private final BiConsumer<EnrollmentMinDto, IEnumEnrollmentStatus.Types> onMove;
    private final Consumer<EnrollmentMinDto> onOpen;
    private final Map<IEnumEnrollmentStatus.Types, Column> columns = new EnumMap<>(IEnumEnrollmentStatus.Types.class);

    /**
     * @param onMove called with the enrollment and the status it was dropped on (a transition the workflow allows)
     * @param onOpen called when a card is clicked
     */
    public EnrollmentBoard(BiConsumer<EnrollmentMinDto, IEnumEnrollmentStatus.Types> onMove,
                           Consumer<EnrollmentMinDto> onOpen) {
        this.onMove = onMove;
        this.onOpen = onOpen;
        addClassName("kanban");
        setWidthFull();
        buildLanes();
    }

    /** Replaces the cards: each enrollment goes to the column of its status. */
    public void setEnrollments(List<EnrollmentMinDto> enrollments) {
        columns.values().forEach(Column::clear);
        if (enrollments != null) {
            enrollments.stream()
                    .filter(enrollment -> enrollment.getStatus() != null)
                    .forEach(enrollment -> columns.get(enrollment.getStatus()).add(enrollment));
        }
        columns.values().forEach(Column::refreshCount);
    }

    private void buildLanes() {
        for (IEnumEnrollmentStatus.Phase phase : IEnumEnrollmentStatus.Phase.values()) {
            Div lane = new Div();
            lane.addClassNames("kanban__lane", "kanban__lane--" + phase.name().toLowerCase());
            Span title = new Span(I18n.t("enrollment.board.phase." + phase.name()));
            title.addClassName("kanban__lane-title");
            Div row = new Div();
            row.addClassName("kanban__columns");
            for (IEnumEnrollmentStatus.Types status : IEnumEnrollmentStatus.Types.values()) {
                if (IEnumEnrollmentStatus.phase(status) == phase) {
                    Column column = new Column(status);
                    columns.put(status, column);
                    row.add(column);
                }
            }
            lane.add(title, row);
            add(lane);
        }
    }

    /** While a card is dragged: columns it may go to are lit, the others dimmed. */
    private void markTargets(IEnumEnrollmentStatus.Types from) {
        columns.forEach((status, column) -> column.markTarget(status == from ? null
                : IEnumEnrollmentStatus.canTransition(from, status)));
    }

    private void clearTargets() {
        columns.values().forEach(column -> column.markTarget(null));
    }

    // ── Column ───────────────────────────────────────────────────────────────

    private final class Column extends Div {

        private final IEnumEnrollmentStatus.Types status;
        private final Div body = new Div();
        private final Span count = new Span("0");
        private final List<EnrollmentMinDto> items = new ArrayList<>();

        Column(IEnumEnrollmentStatus.Types status) {
            this.status = status;
            addClassNames("kanban__column",
                    "kanban__column--" + IEnumEnrollmentStatus.tone(status).name().toLowerCase());

            Div header = new Div();
            header.addClassName("kanban__column-header");
            Span name = new Span(I18n.t("enrollment.status." + status.name()));
            name.addClassName("kanban__column-name");
            count.addClassName("kanban__count");
            header.add(name, count);

            body.addClassName("kanban__column-body");
            add(header, body);

            DropTarget<Div> target = DropTarget.create(body);
            target.setDropEffect(DropEffect.MOVE);
            target.addDropListener(event -> event.getDragData().ifPresent(data -> {
                if (data instanceof EnrollmentMinDto enrollment) {
                    drop(enrollment);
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

        void clear() {
            items.clear();
            body.removeAll();
        }

        void add(EnrollmentMinDto enrollment) {
            items.add(enrollment);
            body.add(card(enrollment));
        }

        void refreshCount() {
            count.setText(String.valueOf(items.size()));
            if (items.isEmpty()) {
                Span empty = new Span(I18n.t("enrollment.board.column.empty"));
                empty.addClassName("kanban__empty");
                body.add(empty);
            }
        }

        /** {@code true} lit as a possible target, {@code false} dimmed, {@code null} neutral. */
        void markTarget(Boolean possible) {
            setClassName("kanban__column--possible", Boolean.TRUE.equals(possible));
            setClassName("kanban__column--blocked", Boolean.FALSE.equals(possible));
            removeClassName("kanban__column--over");
        }

        private void drop(EnrollmentMinDto enrollment) {
            removeClassName("kanban__column--over");
            IEnumEnrollmentStatus.Types from = enrollment.getStatus();
            if (from == status) {
                return;
            }
            if (!IEnumEnrollmentStatus.canTransition(from, status)) {
                AppNotifications.warning(I18n.t("enrollment.board.move.notAllowed",
                        I18n.t("enrollment.status." + from.name()), I18n.t("enrollment.status." + status.name())));
                return;
            }
            onMove.accept(enrollment, status);
        }
    }

    // ── Card ─────────────────────────────────────────────────────────────────

    private Component card(EnrollmentMinDto enrollment) {
        Div card = new Div();
        card.addClassName("kanban__card");

        String student = enrollment.getStudentName() != null ? enrollment.getStudentName() : "-";
        String code = enrollment.getStudent() != null ? " (" + enrollment.getStudent() + ")" : "";
        Span title = new Span(student + code);
        title.addClassName("kanban__card-title");
        title.getElement().setAttribute("title", student + code);

        Div tags = new Div();
        tags.addClassName("kanban__card-tags");
        if (enrollment.getSchoolYear() != null) {
            tags.add(PilotEnumTag.ofLabel(enrollment.getSchoolYear(), "UNKNOWN"));
        }
        if (enrollment.getSchoolClass() != null) {
            tags.add(PilotEnumTag.ofLabel(eu.isygoit.ui.edyra.pilot.views.common.ClassLabel.of(
                    enrollment.getSchoolLevelName(), enrollment.getSchoolClassName(), enrollment.getSchoolClass()),
                    "UNKNOWN"));
        }

        Div meta = new Div();
        meta.addClassName("kanban__card-meta");
        meta.add(VaadinIcon.TAG.create(), new Span(enrollment.getCode() == null ? "-" : enrollment.getCode()));
        if (enrollment.getRegistrationDate() != null) {
            meta.add(VaadinIcon.CALENDAR.create(),
                    new Span(BidiLtr.wrap(LocaleAwareDateFormat.format(enrollment.getRegistrationDate()))));
        }

        card.add(title, tags, meta);
        card.addClickListener(event -> onOpen.accept(enrollment));

        DragSource<Div> source = DragSource.create(card);
        source.setDragData(enrollment);
        source.setEffectAllowed(EffectAllowed.MOVE);
        source.addDragStartListener(event -> {
            card.addClassName("kanban__card--dragging");
            markTargets(enrollment.getStatus());
        });
        source.addDragEndListener(event -> {
            card.removeClassName("kanban__card--dragging");
            clearTargets();
        });
        return card;
    }
}
