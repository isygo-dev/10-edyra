package eu.isygoit.repository;

/**
 * Read-only projection of the columns needed to list a student in a pick-list: no entity is loaded.
 */
public interface StudentLookupView {

    String getCode();

    String getFirstName();

    String getLastName();

    String getClassCode();
}
