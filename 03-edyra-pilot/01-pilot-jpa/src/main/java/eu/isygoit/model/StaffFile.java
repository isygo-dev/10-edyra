package eu.isygoit.model;

import eu.isygoit.model.extendable.FileEntity;
import eu.isygoit.model.schema.ComSchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

/**
 * Staff single attached file.
 * <p>
 * Mirrors {@link InstitutionFile} for consistency across the pilot domain.
 * Backed by the {@code T_STAFF_FILE} secondary table declared on {@link Staff}.
 * <p>
 * Typical content: the primary document of the staff member — most often the
 * employment contract, but could also be the ID card, diploma, or any
 * single "master" document the institution chooses to keep as the
 * canonical attachment.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_STAFF_FILE)
public class StaffFile extends FileEntity<Long> implements IFileEntity {

    @Id
    @SequenceGenerator(
            name = "staff_file_sequence_generator",
            sequenceName = "staff_file_sequence",
            allocationSize = 1
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "staff_file_sequence_generator"
    )
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;
}