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
 * Linked file attached to an {@link BudgetAllocation}.
 * Mirrors {@code SchoolYearLinkedFile} / {@code SchoolLevelLinkedFile}.
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_BUDGET_ALLOCATION_LINKED_FILE)
public class BudgetAllocationLinkedFile extends LinkedFileModel<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "budgetallocation_multi_file_sequence_generator",
            sequenceName = "budgetallocation_multi_file_sequence",
            allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "budgetallocation_multi_file_sequence_generator")
    private Long id;

    @Column(name = SchemaColumnConstantName.C_TENANT, nullable = false, updatable = false)
    private String tenant;
}