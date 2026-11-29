package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import eu.isygoit.dto.data.StatusChangeDto;
import eu.isygoit.i18n.I18n;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;

/**
 * Read-only timeline of the status changes of a student or an enrollment, most recent first: from status to status,
 * the reason and comment, who made the change and when. UI thread only.
 */
public class StatusHistoryDialog extends Dialog {

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withZone(ZoneId.systemDefault());

    /**
     * @param title           dialog title
     * @param statusKeyPrefix bundle prefix of the status labels, e.g. {@code "student.status."}
     * @param changes         history, most recent first
     */
    public StatusHistoryDialog(String title, String statusKeyPrefix, List<StatusChangeDto> changes) {
        setHeaderTitle(title);
        setWidth(StudioDialogLayout.WIDTH_S);

        Div timeline = new Div();
        timeline.addClassName("status-history");
        if (changes == null || changes.isEmpty()) {
            timeline.add(new Span(I18n.t("status.history.empty")));
        } else {
            changes.forEach(change -> timeline.add(entry(change, statusKeyPrefix)));
        }
        add(timeline);
        getFooter().add(new Button(I18n.t("common.close"), event -> close()));
    }

    private static Div entry(StatusChangeDto change, String prefix) {
        Div entry = new Div();
        entry.addClassName("status-history__entry");

        Div transition = new Div();
        transition.addClassName("status-history__transition");
        if (change.getFromStatus() != null) {
            transition.add(StudioEnumTag.ofValue(change.getFromStatus(), prefix.replaceAll("\\.$", "")),
                    new Span(" → "));
        }
        transition.add(StudioEnumTag.ofValue(change.getToStatus(), prefix.replaceAll("\\.$", "")));
        entry.add(transition);

        if (change.getReason() != null) {
            entry.add(line(I18n.t("status.history.reason"), I18n.t("status.reason." + change.getReason().name())));
        }
        if (change.getComment() != null && !change.getComment().isBlank()) {
            entry.add(line(I18n.t("status.history.comment"), change.getComment()));
        }
        String who = change.getChangedBy() == null ? "" : change.getChangedBy();
        String when = change.getChangedAt() == null ? "" : WHEN.format(change.getChangedAt());
        Span meta = new Span((who + " " + when).trim());
        meta.addClassName("status-history__meta");
        entry.add(meta);
        return entry;
    }

    private static Div line(String label, String value) {
        Div line = new Div(new Span(label + ": "), new Span(value));
        line.addClassName("status-history__line");
        return line;
    }
}
