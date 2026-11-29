package eu.isygoit.ui.edyra.studio.views.calendar.dialog;

import eu.isygoit.dto.data.StaffMinDto;

/**
 * Uniform wrapper for a pickable "party" (staff member or parent) used by
 * the calendar event form.
 *
 * <p>Two construction modes:
 * <ul>
 *   <li><b>resolved</b> — loaded from the staff / parent lookup, carries id,
 *       code, name and email;</li>
 *   <li><b>detached</b> — reconstructed from an existing
 *       {@code CalendarEventDto.owner / participants} string when the form
 *       loads for update and the underlying staff/parent cannot be matched.
 *       The raw string is preserved so nothing is lost on round-trip.</li>
 * </ul>
 */
public record PartyOption(Type type, Long id, String code, String firstName,
                          String lastName, String email, String detachedValue) {

    public static PartyOption staff(StaffMinDto s) {
        return new PartyOption(Type.STAFF, s.getId(), s.getCode(),
                s.getFirstName(), s.getLastName(), s.getEmail(), null);
    }

    public static PartyOption parent(Long id, String code, String firstName,
                                     String lastName, String email) {
        return new PartyOption(Type.PARENT, id, code, firstName, lastName, email, null);
    }

    public static PartyOption detached(String raw) {
        return new PartyOption(null, null, null, null, null, null, raw);
    }

    public boolean isDetached() {
        return detachedValue != null;
    }

    public String fullName() {
        if (detachedValue != null) return detachedValue;
        String f = firstName == null ? "" : firstName.trim();
        String l = lastName == null ? "" : lastName.trim();
        String joined = (f + " " + l).trim();
        return joined.isEmpty() ? "?" : joined;
    }

    /**
     * Chip label — "Name &lt;email&gt;".
     */
    public String label() {
        if (detachedValue != null) return detachedValue;
        String name = fullName();
        if (email == null || email.isBlank()) return name;
        return name + " <" + email + ">";
    }

    /**
     * Dropdown label for the owner combo — "Name (code)".
     */
    public String labelWithCode() {
        if (detachedValue != null) return detachedValue;
        String name = fullName();
        String tag = (code != null && !code.isBlank()) ? code : email;
        if (tag == null || tag.isBlank()) return name;
        return name + " (" + tag + ")";
    }

    /**
     * Value written to {@code CalendarEventDto.participants}.
     */
    public String participantValue() {
        return label();
    }

    @Override
    public String toString() {
        return label();
    }

    public enum Type {STAFF, PARENT}
}