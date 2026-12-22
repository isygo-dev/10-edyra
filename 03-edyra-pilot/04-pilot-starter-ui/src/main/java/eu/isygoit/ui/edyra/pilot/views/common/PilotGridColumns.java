package eu.isygoit.ui.edyra.pilot.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.ManagementGridSupport;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Reusable columns for the table mode of the pilot views: a photo column and an actions column, so every table
 * shows the same image and the same row actions as its cards.
 */
@Slf4j
public final class PilotGridColumns {

    private PilotGridColumns() {
    }

    /**
     * Enum column rendered as the coloured, translated tag used on the cards.
     */
    public static <T> Grid.Column<T> tagColumn(Grid<T> grid, String header, Function<T, ? extends Enum<?>> value,
                                               String translationPrefix) {
        return grid.addComponentColumn(row -> {
            Enum<?> v = value.apply(row);
            return v == null ? new Span() : PilotEnumTag.of(v, translationPrefix);
        }).setHeader(header).setAutoWidth(true).setFlexGrow(0);
    }

    /**
     * Active / inactive column rendered as the coloured tag used on the cards.
     */
    public static <T> Grid.Column<T> activeColumn(Grid<T> grid, String header, Function<T, Boolean> active) {
        return grid.addComponentColumn(row -> {
            boolean on = Boolean.TRUE.equals(active.apply(row));
            return PilotEnumTag.ofLabel(eu.isygoit.i18n.I18n.t(on ? "grid.status.active" : "grid.status.inactive"),
                    on ? "ACTIVE" : "INACTIVE");
        }).setHeader(header).setAutoWidth(true).setFlexGrow(0);
    }

    public static String date(LocalDate value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    public static String dateTime(LocalDateTime value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    /**
     * A measure with its unit, "-" when missing.
     */
    public static String number(Double value, String unit) {
        if (value == null) {
            return "-";
        }
        String text = value == Math.rint(value) ? String.valueOf(value.longValue()) : String.valueOf(value);
        return unit == null || unit.isBlank() ? text : text + " " + unit;
    }

    /**
     * An amount in the currency of the institution, "-" when missing. The per-record currency is no longer used:
     * the institution profile sets one currency for every amount.
     */
    public static String amount(BigDecimal value, String ignoredRecordCurrency) {
        return eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.format(value);
    }

    /**
     * Cache to hand to {@link #photoColumn}: safe to fill from the background threads.
     */
    public static Map<Long, byte[]> newPhotoCache() {
        return new ConcurrentHashMap<>();
    }

    /**
     * Round photo column. The image is downloaded off the UI thread (with the caller's security context) and set on
     * the avatar when it arrives; downloaded images are kept in {@code cache} so sorting or paging does not fetch
     * them again. Until then the avatar shows the initials.
     *
     * @param nameOf  full name, used for the initials and the accessible name
     * @param idOf    id of the row (rows without id keep the initials)
     * @param imageOf downloads the photo bytes, may return {@code null}
     * @param cache   per-view cache, id to bytes (empty array = no photo)
     */
    public static <T> Grid.Column<T> photoColumn(Grid<T> grid, Function<T, String> nameOf, Function<T, Long> idOf,
                                                 Function<Long, byte[]> imageOf, Map<Long, byte[]> cache) {
        return grid.addComponentColumn(row -> {
            Avatar avatar = new Avatar(nameOf.apply(row));
            avatar.addThemeVariants(AvatarVariant.LUMO_LARGE);
            avatar.addClassName("management-grid__photo");
            Long id = idOf.apply(row);
            if (id != null) {
                bind(avatar, id, imageOf, cache);
            }
            return avatar;
        }).setKey(ManagementGridSupport.IMAGE_COLUMN_KEY).setHeader("").setWidth("64px").setFlexGrow(0);
    }

    private static void bind(Avatar avatar, Long id, Function<Long, byte[]> imageOf, Map<Long, byte[]> cache) {
        byte[] known = cache.get(id);
        if (known != null) {
            show(avatar, id, known);
            return;
        }
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        ContextAwareAsync.supplyAsync(() -> {
            try {
                byte[] bytes = imageOf.apply(id);
                return bytes == null ? new byte[0] : bytes;
            } catch (Exception ex) {
                log.debug("No photo for row {}", id, ex);
                return new byte[0];
            }
        }).whenComplete((bytes, error) -> {
            byte[] result = error == null ? bytes : new byte[0];
            cache.put(id, result);
            ui.access(() -> show(avatar, id, result));
        });
    }

    private static void show(Avatar avatar, Long id, byte[] bytes) {
        if (bytes.length > 0) {
            avatar.setImageResource(new StreamResource("photo_" + id + ".jpg", () -> new ByteArrayInputStream(bytes)));
        }
    }

    /**
     * Actions column with the same icon buttons as the cards (same look, tooltip and keyboard focus).
     */
    public static <T> Grid.Column<T> actionsColumn(Grid<T> grid, List<RowAction<T>> actions) {
        return grid.addComponentColumn(row -> {
            List<Component> buttons = new ArrayList<>();
            for (RowAction<T> action : actions) {
                if (!action.visible().test(row)) {
                    continue;
                }
                Button button = new Button(action.icon().create());
                button.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                button.addClassName("wams-action-btn");
                if (action.danger()) {
                    button.addClassName("wams-action-btn--danger");
                }
                button.setTooltipText(action.tooltip());
                button.setAriaLabel(action.tooltip());
                button.addClickListener(e -> action.handler().accept(row));
                buttons.add(button);
            }
            // first four actions inline, the rest in the "…" menu
            return ManagementGridSupport.buildActionsCell(buttons);
        }).setHeader("").setAutoWidth(true).setFlexGrow(0);
    }

    /**
     * One row action: an icon button with a tooltip.
     */
    public record RowAction<T>(VaadinIcon icon, String tooltip, Consumer<T> handler, boolean danger,
                               java.util.function.Predicate<T> visible) {

        public RowAction(VaadinIcon icon, String tooltip, Consumer<T> handler, boolean danger) {
            this(icon, tooltip, handler, danger, row -> true);
        }

        public static <T> RowAction<T> of(VaadinIcon icon, String tooltip, Consumer<T> handler) {
            return new RowAction<>(icon, tooltip, handler, false);
        }

        public static <T> RowAction<T> danger(VaadinIcon icon, String tooltip, Consumer<T> handler) {
            return new RowAction<>(icon, tooltip, handler, true);
        }

        /**
         * The same action, shown only on the rows that match.
         */
        public RowAction<T> when(java.util.function.Predicate<T> visible) {
            return new RowAction<>(icon, tooltip, handler, danger, visible);
        }
    }
}
