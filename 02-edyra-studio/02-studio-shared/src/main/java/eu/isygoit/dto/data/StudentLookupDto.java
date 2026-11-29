package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Minimal identity of a student for pick-lists (e.g. choosing the members of a teaching group): the business code,
 * the name, and the class the student was found in. No entity detail, no files.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentLookupDto {

    /**
     * Business code unique per tenant. Example: {@code "STU000451"}.
     */
    private String code;

    /**
     * First name. Example: {@code "Yasmine"}.
     */
    private String firstName;

    /**
     * Last name. Example: {@code "Trabelsi"}.
     */
    private String lastName;

    /**
     * Code of the requested class the student belongs to. Example: {@code "CLS000012"}.
     */
    private String classCode;
}
