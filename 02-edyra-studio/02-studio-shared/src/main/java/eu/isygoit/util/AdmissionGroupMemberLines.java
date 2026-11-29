package eu.isygoit.util;

import eu.isygoit.dto.data.AdmissionGroupLineErrorDto;
import eu.isygoit.dto.data.AdmissionGroupMemberLineDto;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reads the bulk entry of the members of a group: one person per line, {@code last name; first name; e-mail;
 * phone} (the last two optional). The separator is a semicolon, otherwise a tab, otherwise a comma. Blank lines are
 * skipped. A line that cannot be used is reported with its number and a cause code and does not stop the others;
 * more than {@link #MAX_LINES} lines are refused from the first excess line on.
 *
 * <p>Pure and stateless: shared by the screen (preview) and the server (which checks the same rules again).
 */
public final class AdmissionGroupMemberLines {

    /**
     * Most lines accepted in one entry.
     */
    public static final int MAX_LINES = 200;

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private AdmissionGroupMemberLines() {
    }

    public static Parsed parse(String text) {
        List<AdmissionGroupMemberLineDto> lines = new ArrayList<>();
        List<AdmissionGroupLineErrorDto> errors = new ArrayList<>();
        if (text == null) {
            return new Parsed(lines, errors);
        }
        String[] rows = text.split("\\R", -1);
        int used = 0;
        for (int index = 0; index < rows.length; index++) {
            String row = rows[index];
            if (row.isBlank()) {
                continue;
            }
            int number = index + 1;
            if (++used > MAX_LINES) {
                errors.add(error(number, "limit"));
                break;
            }
            String[] cells = split(row);
            if (cells.length < 2 || cells.length > 4) {
                errors.add(error(number, "columns"));
                continue;
            }
            AdmissionGroupMemberLineDto line = new AdmissionGroupMemberLineDto(
                    clean(cells[0]), clean(cells[1]), cells.length > 2 ? clean(cells[2]) : null,
                    cells.length > 3 ? clean(cells[3]) : null);
            String cause = check(line);
            if (cause != null) {
                errors.add(error(number, cause));
            } else {
                lines.add(line);
            }
        }
        return new Parsed(lines, errors);
    }

    /**
     * The cause a line is refused for ({@code name}, {@code email}), {@code null} when it can be used.
     */
    public static String check(AdmissionGroupMemberLineDto line) {
        if (line == null || line.getLastName() == null || line.getLastName().isBlank()
                || line.getFirstName() == null || line.getFirstName().isBlank()) {
            return "name";
        }
        if (line.getContactEmail() != null && !line.getContactEmail().isBlank()
                && !EMAIL.matcher(line.getContactEmail().trim()).matches()) {
            return "email";
        }
        return null;
    }

    private static String[] split(String row) {
        String separator = row.contains(";") ? ";" : row.contains("\t") ? "\t" : ",";
        return row.split(Pattern.quote(separator), -1);
    }

    private static String clean(String cell) {
        return cell == null || cell.isBlank() ? null : cell.trim();
    }

    private static AdmissionGroupLineErrorDto error(int line, String cause) {
        return new AdmissionGroupLineErrorDto(line, cause);
    }

    /**
     * The lines of a text, and the lines refused.
     */
    public record Parsed(List<AdmissionGroupMemberLineDto> lines, List<AdmissionGroupLineErrorDto> errors) {
    }
}
