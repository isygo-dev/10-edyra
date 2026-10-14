package eu.isygoit.repository;

import eu.isygoit.enums.IEnumStudentStatus;

/**
 * Read-only projection of the columns needed to place a student on a map: no entity is loaded.
 */
public interface StudentLocationView {

    Long getId();

    String getCode();

    String getFirstName();

    String getLastName();

    String getAddress();

    String getCity();

    String getPostalCode();

    String getCountry();

    IEnumStudentStatus.Types getStatus();
}
