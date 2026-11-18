package eu.isygoit.enums;

import java.util.List;
import java.util.Set;

/**
 * Status of a group of admission prospects.
 *
 * <p>{@code NEW} becomes {@code ACTIVE} by itself when the first member is added; {@code CONFIRMED} (visit
 * confirmed with the coordinator) is set by hand, once the group has members. {@code CANCELLED} (visit cancelled by
 * the school) and {@code LOST} (the group chose elsewhere) are set only by closing the group, which also closes its
 * open members as lost; a closed group is read-only.
 */
public interface IEnumGroupStatus {

    /**
     * Statuses a user may set through the generic create/update.
     */
    List<Types> MANUAL = List.of(Types.NEW, Types.ACTIVE, Types.CONFIRMED);

    /**
     * Statuses that close the group: set by the close action only, final.
     */
    Set<Types> CLOSING = Set.of(Types.CANCELLED, Types.LOST);

    static boolean isClosed(Types status) {
        return status != null && CLOSING.contains(status);
    }

    enum Types implements IEnum {

        NEW("New"),
        ACTIVE("Active"),
        CONFIRMED("Confirmed"),
        CANCELLED("Cancelled"),
        LOST("Lost");

        private final String meaning;

        Types(String meaning) {
            this.meaning = meaning;
        }

        @Override
        public String meaning() {
            return meaning;
        }
    }
}
