package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Student general information.
 * <p>
 * Single source of truth for a student's identity, family units, academic
 * record, learning profile, medical info, and branding (image + attached
 * files). Scoped per tenant — one row per student per tenant.
 * <p>
 * Covers all education-institution pupil profiles: primary, secondary,
 * high-school, university, vocational training, lifelong learning.
 * <p>
 * Out of scope: platform behaviour configuration — see {@link Settings}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_STUDENT,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_STUDENT_TENANT_CODE,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_CODE
                        }
                ),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_STUDENT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_STUDENT_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_STUDENT_CATEGORY,
                        columnList = SchemaColumnConstantName.C_STUDENT_CATEGORY),
                @Index(name = SchemaIndexConstantName.IDX_STUDENT_STATUS,
                        columnList = SchemaColumnConstantName.C_STATUS)
        }
)
@SecondaryTable(
        name = SchemaTableConstantName.T_STUDENT_FILE,
        pkJoinColumns = @PrimaryKeyJoinColumn(
                name = SchemaColumnConstantName.C_ID,
                referencedColumnName = SchemaColumnConstantName.C_ID,
                foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_STUDENT_FILE_REF_FILE)
        )
)
public class Student extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IImageEntity, ISingleFileEntity,
        IMultiFileEntity<StudentLinkedFile>,
        IStatusAssignable<IEnumStudentStatus.Types> {

    /**
     * SQL fragment: id of the most recently created enrollment of the student being loaded.
     */
    private static final String LATEST_ENROLLMENT_ID =
            "(SELECT MAX(e2.ID) FROM T_ENROLLMENT e2 WHERE e2.STUDENT = CODE)";

    @Id
    @SequenceGenerator(name = "student_seq_generator", sequenceName = "student_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    /* ---- Identity ---- */

    @Column(name = SchemaColumnConstantName.C_TITLE, length = 20)
    private String title;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_FIRST_NAME, nullable = false, length = 50)
    private String firstName;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_LAST_NAME, nullable = false, length = 50)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_GENDER,
            length = IEnumGender.STR_ENUM_SIZE, nullable = false)
    private IEnumGender.Types gender;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_BIRTH_DATE, nullable = false)
    private LocalDate birthDate;

    @Column(name = SchemaColumnConstantName.C_BIRTH_PLACE, length = 100)
    private String birthPlace;

    @Column(name = SchemaColumnConstantName.C_NATIONAL_IDENTIFIER, length = 50)
    private String nationalId;

    @Column(name = SchemaColumnConstantName.C_NATIONALITY, length = 100)
    private String nationality;

    @Column(name = SchemaColumnConstantName.C_EMAIL, length = 100)
    private String email;

    @Column(name = SchemaColumnConstantName.C_PHONE, length = 20)
    private String phone;

    @Column(name = SchemaColumnConstantName.C_ADDRESS, length = 255)
    private String address;

    @Column(name = SchemaColumnConstantName.C_CITY, length = 100)
    private String city;

    @Column(name = SchemaColumnConstantName.C_POSTAL_CODE, length = 20)
    private String postalCode;

    @Column(name = SchemaColumnConstantName.C_COUNTRY, length = 100)
    private String country;

    /* ---- Parents — unidirectional ---- */

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(
            name = SchemaColumnConstantName.C_STUDENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LINK_REF_STUDENT)
    )
    private List<StudentParentLink> parents;

    /* ---- Academic record ---- */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_STUDENT_CATEGORY, length = 50)
    private String studentCategory;

    /**
     * Admission number of the student: "ADM-" followed by the student code, assigned by the backend when the
     * student is created and never changed afterwards (kept as its own value so it stays stable even if the code
     * generation rules change later). No client ever sets it.
     */
    @Column(name = SchemaColumnConstantName.C_ADMISSION_NUMBER, length = 50, updatable = false)
    private String admissionNumber;

    /**
     * Registration number of the student's most recent enrollment (that enrollment's code). Derived on every read
     * from the enrollments, never stored on the student and never written by a client.
     */
    @Formula("(SELECT e.CODE FROM T_ENROLLMENT e WHERE e.ID = " + LATEST_ENROLLMENT_ID + ")")
    private String registrationNumber;

    /**
     * Date of the student's most recent enrollment (its registration date). Derived on every read from the
     * enrollments, never stored on the student and never written by a client.
     */
    @Formula("(SELECT e.REGISTRATION_DATE FROM T_ENROLLMENT e WHERE e.ID = " + LATEST_ENROLLMENT_ID + ")")
    private LocalDate enrollmentDate;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_SCHOOL, length = 200)
    private String previousSchool;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_CLASS, length = 50)
    private String previousClass;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_STUDENT_LEVELS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STUDENT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LEVELS_REF_STUDENT)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_SCHOOL_LEVEL,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LEVELS_REF_SCHOOL_LEVEL))
    )
    private List<SchoolLevel> levels;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_STUDENT_CLASSES,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STUDENT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_CLASSES_REF_STUDENT)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_SCHOOL_CLASS,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_CLASSES_REF_SCHOOL_CLASS))
    )
    private List<SchoolClass> classes;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumStudentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumStudentStatus.Types status;

    /* ---- Learning profile ---- */

    @ElementCollection
    @CollectionTable(
            name = SchemaTableConstantName.T_STUDENT_LANGUAGES,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STUDENT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LANGUAGES_REF_STUDENT)))
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_LANGUAGE, length = IEnumLanguage.STR_ENUM_SIZE)
    private List<IEnumLanguage.Types> languages;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_HAS_SPECIAL_NEEDS)
    private Boolean hasSpecialNeeds = false;

    @Lob
    @Column(name = SchemaColumnConstantName.C_SPECIAL_NEEDS_DESCRIPTION)
    private String specialNeedsDescription;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_HAS_SCHOLARSHIP)
    private Boolean hasScholarship = false;

    @Column(name = SchemaColumnConstantName.C_SCHOLARSHIP_REFERENCE, length = 200)
    private String scholarshipReference;

    /* ---- Medical ---- */

    @Column(name = SchemaColumnConstantName.C_BLOOD_TYPE, length = 10)
    private String bloodType;


    @ElementCollection
    @CollectionTable(
            name = SchemaTableConstantName.T_STUDENT_ALLERGIES,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STUDENT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ALLERGIES_REF_STUDENT)))
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ALLERGY, length = SchemaConstantSize.S_NAME)
    private List<String> allergies;

    @Lob
    @Column(name = SchemaColumnConstantName.C_MEDICAL_NOTES)
    private String medicalNotes;

    /* ---- General notes ---- */

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;

    /* ---- IImageEntity ---- */

    @Column(name = SchemaColumnConstantName.C_IMAGE_PATH)
    private String imagePath;

    /* ---- IFileEntity : SecondaryTable / T_STUDENT_FILE ---- */

    @Column(name = SchemaColumnConstantName.C_FILE_NAME,
            table = SchemaTableConstantName.T_STUDENT_FILE)
    private String fileName;

    @Column(name = SchemaColumnConstantName.C_ORIGINAL_FILE_NAME,
            table = SchemaTableConstantName.T_STUDENT_FILE)
    private String originalFileName;

    @ColumnDefault("'NA'")
    @Column(name = SchemaColumnConstantName.C_PATH,
            table = SchemaTableConstantName.T_STUDENT_FILE)
    private String path;

    @Column(name = SchemaColumnConstantName.C_EXTENSION,
            table = SchemaTableConstantName.T_STUDENT_FILE)
    private String extension;

    @Column(name = SchemaColumnConstantName.C_TYPE,
            table = SchemaTableConstantName.T_STUDENT_FILE)
    private String mimetype;

    @Column(name = ComSchemaColumnConstantName.C_CRC_16, table = SchemaTableConstantName.T_STUDENT_FILE)
    private Long crc16;

    @Column(name = ComSchemaColumnConstantName.C_CRC_32, table = SchemaTableConstantName.T_STUDENT_FILE)
    private Long crc32;

    @Column(name = ComSchemaColumnConstantName.C_SIZE, table = SchemaTableConstantName.T_STUDENT_FILE)
    private Long size;

    @OrderBy(ComSchemaColumnConstantName.C_VERSION + " ASC")
    @Column(name = ComSchemaColumnConstantName.C_VERSION, table = SchemaTableConstantName.T_STUDENT_FILE)
    private Long version;

    /**
     * Stored as a single JSON column (e.g. {"mimetype":"…","category":"…","extension":"…"}).
     * Keeps the existing C_TAG column — no join table required.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = ComSchemaColumnConstantName.C_TAG,
            table = SchemaTableConstantName.T_STUDENT_FILE)
    private Map<String, String> tags;

    @Criteria(1)
    @Column(name = ComSchemaColumnConstantName.C_CATEGORY, table = SchemaTableConstantName.T_STUDENT_FILE)
    private String fileCategory;

    /**
     * When the stored file was first uploaded (file audit, in the file table).
     */
    @CreatedDate
    @Column(name = ComSchemaColumnConstantName.C_CREATE_DATE, table = SchemaTableConstantName.T_STUDENT_FILE)
    private LocalDateTime fileCreateDate;

    /**
     * When the stored file was last uploaded or replaced (file audit, in the file table).
     */
    @LastModifiedDate
    @Column(name = ComSchemaColumnConstantName.C_UPDATE_DATE, table = SchemaTableConstantName.T_STUDENT_FILE)
    private LocalDateTime fileUpdateDate;

    /* ---- IMultiFileEntity ---- */

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(
            name = SchemaColumnConstantName.C_STUDENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_STUDENT)
    )
    private List<StudentLinkedFile> additionalFiles;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_STUDENT_INCIDENTS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STUDENT_ID,
                    referencedColumnName = SchemaColumnConstantName.C_ID,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_STUDENT_INCIDENT_REF_STUDENT)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_INCIDENT_ID,
                    referencedColumnName = SchemaColumnConstantName.C_ID,
                    unique = true,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_STUDENT_INCIDENT_REF_INCIDENT))
    )
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Incident> incidents = new ArrayList<>();
}