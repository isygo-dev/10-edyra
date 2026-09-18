package eu.isygoit.model;

import eu.isygoit.model.extendable.FileEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.DynamicUpdate;

import java.util.List;

/**
 * Institution general information.
 * <p>
 * Single source of truth for the institution's identity, address, contact,
 * leadership, academic capacity, and branding. Scoped per tenant — one row
 * per tenant.
 * <p>
 * Out of scope: platform behaviour configuration (notifications, security,
 * integrations, reports, UI theme) — see {@link Settings}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_INSTITUTION_FILE)
public class InstitutionFile extends FileEntity<Long> implements IFileEntity {

    @Id
    @SequenceGenerator(name = "institution_file_sequence_generator", sequenceName = "institution_file_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "institution_file_sequence_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)

    private Long id;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_INSTITUTION_FILE_TAGS
            , joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_INSTITUTION,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TAGS_REF_INSTITUTION_FILE)))
    @Column(name = SchemaColumnConstantName.C_TAG_OWNER)
    private List<String> tags;
}