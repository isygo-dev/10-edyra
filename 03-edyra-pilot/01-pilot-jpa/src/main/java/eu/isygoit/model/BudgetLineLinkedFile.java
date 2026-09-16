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
 * Linked file attached to an {@link BudgetLineItem}.
 * Mirrors {@code SchoolYearLinkedFile} / {@code SchoolLevelLinkedFile}.
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_BUDGET_LINE_LINKED_FILE)
public class BudgetLineLinkedFile extends LinkedFileModel<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "budget_line_multi_file_sequence_generator",
            sequenceName = "budget_line_multi_file_sequence",
            allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "budget_line_multi_file_sequence_generator")
    private Long id;

    @Column(name = SchemaColumnConstantName.C_TENANT, nullable = false, updatable = false)
    private String tenant;
}