package eu.isygoit.model;

import eu.isygoit.model.extendable.LinkedFileModel;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Additional (multi) linked file of {@link Department}.
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_DEPARTMENT_LINKED_FILE)
public class DepartmentLinkedFile extends LinkedFileModel<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "department_multi_file_sequence_generator",
            sequenceName = "department_multi_file_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "department_multi_file_sequence_generator")
    private Long id;

    @Column(name = SchemaColumnConstantName.C_TENANT, nullable = false, updatable = false)
    private String tenant;
}