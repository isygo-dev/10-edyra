package eu.isygoit.ui.edyra.studio.views.academic.enrollment;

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
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.common.ClassLabel;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Kanban board of the enrollments: one column per status, grouped in lanes by phase (admission, registration,
 * attending, closed), each enrollment a compact card with the student's initials, class and registration data.
 *
 * <p>A card is dragged onto another column to change its status. While it is dragged the columns it may go to light
 * up and the others are dimmed; a drop on a column the workflow does not allow is refused with a message. The board
 * never changes a status itself: it hands the request to {@code onMove}, which opens the usual status dialog (reason,
 * blockers, confirmation), and a card only moves when the view reloads the board after the change. Each card also
 * has a "change status" button, the way to do the same without dragging (keyboard, touch).
 *
 * <p><b>Style.</b> This class only sets class names; every look of the board is in
 * {@code styles/scss/enrollment-board.scss}, loaded with {@code @CssImport}. UI thread only.
 */
@CssImport("./styles/scss/enrollment-board.scss")
public class EnrollmentBoard extends Div {

    private final BiConsumer<EnrollmentMinDto, IEnumEnrollmentStatus.Types> onMove;
    private final Consumer<EnrollmentMinDto> onOpen;
    private final Consumer<EnrollmentMinDto> onChangeStatus;
    private final Map<IEnumEnrollmentStatus.Types, Column> columns = new EnumMap<>(IEnumEnrollmentStatus.Types.class);
    private final Map<IEnumEnrollmentStatus.Phase, Span> laneCounts = new EnumMap<>(IEnumEnrollmentStatus.Phase.class);

    /**
     * @param onMove         called with the enrollment and the status it was dropped on (a transition the workflow
     *                       allows)
     * @param onOpen         called when a card is clicked
     * @param onChangeStatus called when the "change status" button of a card is clicked
     */
    public EnrollmentBoard(BiConsumer<EnrollmentMinDto, IEnumEnrollmentStatus.Types> onMove,
                           Consumer<EnrollmentMinDto> onOpen,
                           Consumer<EnrollmentMinDto> onChangeStatus) {
        this.onMove = onMove;
        this.onOpen = onOpen;
        this.onChangeStatus = onChangeStatus;
        addClassName("kanban");
        getElement().setAttribute("role", "list");
        getElement().setAttribute("aria-label", I18n.t("enrollment.view.title"));
        buildLanes();
    }

    private static String tone(IEnumEnrollmentStatus.Types status) {
        return IEnumEnrollmentStatus.tone(status).name().toLowerCase();
    }

    private static Component metaItem(VaadinIcon icon, String text) {
        Div item = new Div(icon.create(), new Span(text));
        item.addClassName("kanban__meta-item");
        return item;
    }

    /**
     * The student photo, read when the browser asks for the image. A student without a photo (or a failed read)
     * gives an empty image, which the avatar replaces with the initials.
     */
    private static InputStream photo(Long studentId) {
        try {
            var response = SpringContextUtil.getBean(StudentFacadeServiceApi.class).downloadImage(studentId);
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                if (bytes != null && bytes.length > 0) {
                    return new ByteArrayInputStream(bytes);
                }
            }
        } catch (Exception noPhoto) {
            // no photo: the initials are shown
        }
        return new ByteArrayInputStream(new byte[0]);
    }

    /**
     * Replaces the cards: each enrollment goes to the column of its status.
     */
    public void setEnrollments(List<EnrollmentMinDto> enrollments) {
        columns.values().forEach(Column::clear);
        if (enrollments != null) {
            enrollments.stream()
                    .filter(enrollment -> enrollment.getStatus() != null)
                    .forEach(enrollment -> columns.get(enrollment.getStatus()).add(enrollment));
        }
        columns.values().forEach(Column::refresh);
        laneCounts.forEach((phase, count) -> count.setText(String.valueOf(columns.entrySet().stream()
                .filter(entry -> IEnumEnrollmentStatus.phase(entry.getKey()) == phase)
                .mapToInt(entry -> entry.getValue().size())
                .sum())));
    }

    private void buildLanes() {
        for (IEnumEnrollmentStatus.Phase phase : IEnumEnrollmentStatus.Phase.values()) {
            Div lane = new Div();
            lane.addClassNames("kanban__lane", "kanban__lane--" + phase.name().toLowerCase());

            Span dot = new Span();
            dot.addClassName("kanban__lane-dot");
            Span title = new Span(I18n.t("enrollment.board.phase." + phase.name()));
            title.addClassName("kanban__lane-title");
            Span count = new Span("0");
            count.addClassName("kanban__lane-count");
            laneCounts.put(phase, count);
            Div header = new Div(dot, title, count);
            header.addClassName("kanban__lane-header");

            Div row = new Div();
            row.addClassName("kanban__columns");
            for (IEnumEnrollmentStatus.Types status : IEnumEnrollmentStatus.Types.values()) {
                if (IEnumEnrollmentStatus.phase(status) == phase) {
                    Column column = new Column(status);
                    columns.put(status, column);
                    row.add(column);
                }
            }
            lane.add(header, row);
            add(lane);
        }
    }

    // ── Column ───────────────────────────────────────────────────────────────

    /**
     * While a card is dragged: columns it may go to are lit, the others dimmed.
     */
    private void markTargets(IEnumEnrollmentStatus.Types from) {
        columns.forEach((status, column) -> column.markTarget(status == from ? null
                : IEnumEnrollmentStatus.canTransition(from, status)));
    }

    // ── Card ─────────────────────────────────────────────────────────────────

    private void clearTargets() {
        columns.values().forEach(column -> column.markTarget(null));
    }

    private Component card(EnrollmentMinDto enrollment) {
        Div card = new Div();
        card.addClassNames("kanban__card", "kanban__card--" + tone(enrollment.getStatus()));
        card.getElement().setAttribute("role", "listitem");
        card.getElement().setAttribute("tabindex", "0");

        String student = enrollment.getStudentName() != null ? enrollment.getStudentName() : "-";
        Avatar avatar = new Avatar(student);   // the photo when there is one, else the initials
        avatar.addClassName("kanban__avatar");
        if (enrollment.getStudentId() != null) {
            Long studentId = enrollment.getStudentId();
            avatar.setImageResource(new StreamResource("student-" + studentId + ".jpg", () -> photo(studentId)));
        }

        Span title = new Span(student);
        title.addClassName("kanban__card-title");
        title.getElement().setAttribute("title", student);
        Span subtitle = new Span(enrollment.getStudent() == null ? "" : enrollment.getStudent());
        subtitle.addClassName("kanban__card-subtitle");
        Div identity = new Div(title, subtitle);
        identity.addClassName("kanban__card-identity");

        Button change = new Button(VaadinIcon.EXCHANGE.create(), event -> onChangeStatus.accept(enrollment));
        change.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
        change.addClassName("kanban__card-action");
        change.setTooltipText(I18n.t("enrollment.card.change.status.tooltip"));
        change.setAriaLabel(I18n.t("enrollment.card.change.status.tooltip"));
        // a click on the button must not open the details behind it
        change.getElement().executeJs("this.addEventListener('click', e => e.stopPropagation());");

        Div top = new Div(avatar, identity, change);
        top.addClassName("kanban__card-top");

        Div tags = new Div();
        tags.addClassName("kanban__card-tags");
        if (enrollment.getSchoolYear() != null) {
            tags.add(StudioEnumTag.ofLabel(enrollment.getSchoolYear(), "UNKNOWN"));
        }
        if (enrollment.getSchoolClass() != null) {
            tags.add(StudioEnumTag.ofLabel(ClassLabel.of(enrollment.getSchoolLevelName(),
                    enrollment.getSchoolClassName(), enrollment.getSchoolClass()), "UNKNOWN"));
        }

        Div meta = new Div();
        meta.addClassName("kanban__card-meta");
        meta.add(metaItem(VaadinIcon.TAG, enrollment.getCode() == null ? "-" : enrollment.getCode()));
        if (enrollment.getRegistrationDate() != null) {
            meta.add(metaItem(VaadinIcon.CALENDAR,
                    BidiLtr.wrap(LocaleAwareDateFormat.format(enrollment.getRegistrationDate()))));
        }

        card.add(top);
        if (tags.getComponentCount() > 0) {
            card.add(tags);
        }
        card.add(meta);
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

    private final class Column extends Div {

        private final IEnumEnrollmentStatus.Types status;
        private final Div body = new Div();
        private final Span count = new Span("0");
        private final List<EnrollmentMinDto> items = new ArrayList<>();

        Column(IEnumEnrollmentStatus.Types status) {
            this.status = status;
            addClassNames("kanban__column", "kanban__column--" + tone(status));

            Span name = new Span(I18n.t("enrollment.status." + status.name()));
            name.addClassName("kanban__column-name");
            name.getElement().setAttribute("title", name.getText());
            count.addClassName("kanban__count");
            Div header = new Div(name, count);
            header.addClassName("kanban__column-header");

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

        int size() {
            return items.size();
        }

        void clear() {
            items.clear();
            body.removeAll();
        }

        void add(EnrollmentMinDto enrollment) {
            items.add(enrollment);
            body.add(card(enrollment));
        }

        /**
         * Updates the count and shows the placeholder of an empty column.
         */
        void refresh() {
            count.setText(String.valueOf(items.size()));
            if (items.isEmpty()) {
                Span label = new Span(I18n.t("enrollment.board.column.empty"));
                Div empty = new Div(VaadinIcon.DOWNLOAD_ALT.create(), label);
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
}
