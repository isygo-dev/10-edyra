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
 * Student single attached file.
 * <p>
 * Mirrors {@link InstitutionFile} and {@link StaffFile} for consistency across
 * the pilot domain. Backed by the {@code T_STUDENT_FILE} secondary table
 * declared on {@link Student}.
 * <p>
 * Typical content: the primary document of the student — most often the
 * registration form, but could also be the ID card, birth certificate, or any
 * single "master" document the institution chooses to keep as the canonical
 * attachment.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_STUDENT_FILE)
public class StudentFile extends FileEntity<Long> implements IFileEntity {

    @Id
    @SequenceGenerator(
            name = "student_file_sequence_generator",
            sequenceName = "student_file_sequence",
            allocationSize = 1
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "student_file_sequence_generator"
    )
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;
}