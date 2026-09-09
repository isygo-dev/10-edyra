package eu.isygoit.model;

import eu.isygoit.model.extendable.LinkedFileModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * The type SchoolYear linked file.
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "SCHOOLYEAR_LINKED_FILE")
public class SchoolYearLinkedFile extends LinkedFileModel<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "schoolyear_multi_file_sequence_generator", sequenceName = "schoolyear_multi_file_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "schoolyear_multi_file_sequence_generator")
    @Setter
    private Long id;

    @Setter
    @Column(name = "TENANT_ID", nullable = false, updatable = false)
    private String tenant;
}
