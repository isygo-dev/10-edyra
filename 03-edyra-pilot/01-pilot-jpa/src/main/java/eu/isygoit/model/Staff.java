package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.*;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Staff general information.
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful for school administration: {@code code}, {@code lastName},
 * {@code role}, {@code status}, {@code department}.
 * Free-text search over the remaining fields is handled client-side by
 * {@code StaffView.matchesSearch(...)}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_STAFF,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_STAFF_TENANT_CODE,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_CODE
                        }
                ),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_STAFF_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = @Index(
                name = SchemaIndexConstantName.IDX_STAFF_TENANT,
                columnList = SchemaColumnConstantName.C_TENANT
        )
)
@SecondaryTable(
        name = SchemaTableConstantName.T_STAFF_FILE,
        pkJoinColumns = @PrimaryKeyJoinColumn(
                name = SchemaColumnConstantName.C_ID,
                referencedColumnName = SchemaColumnConstantName.C_ID,
                foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_STAFF_FILE_REF_FILE)
        )
)
public class Staff extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IImageEntity,
        IFileEntity,
        IMultiFileEntity<StaffLinkedFile>,
        IStatusAssignable<IEnumStaffStatus.Types> {

    @Id
    @SequenceGenerator(name = "staff_seq_generator", sequenceName = "staff_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "staff_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    /* ==================================================================
     * Identity
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_TITLE, length = 20)
    private String title;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_FIRST_NAME, nullable = false, length = 50)
    private String firstName;

    /* ── Criteria #2 : roster lookup ─────────────────────────── */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_LAST_NAME, nullable = false, length = 50)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_GENDER,
            length = IEnumGender.STR_ENUM_SIZE, nullable = false)
    private IEnumGender.Types gender;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_BIRTH_DATE)
    private LocalDate birthDate;

    @Column(name = SchemaColumnConstantName.C_NATIONAL_IDENTIFIER, length = 50)
    private String nationalId;

    @Column(name = SchemaColumnConstantName.C_EMAIL, length = 100)
    private String email;

    @Criteria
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

    @Column(name = SchemaColumnConstantName.C_EMERGENCY_CONTACT_NAME, length = 100)
    private String emergencyContactName;

    @Column(name = SchemaColumnConstantName.C_EMERGENCY_CONTACT_PHONE, length = 20)
    private String emergencyContactPhone;

    /* ==================================================================
     * Professional assignment
     * ================================================================== */

    /* ── Criteria #3 : organisational role (enum) ────────────── */

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ROLE,
            length = IEnumStaffRole.STR_ENUM_SIZE, nullable = false)
    private IEnumStaffRole.Types role;

    /* ── Criteria #4 : lifecycle (enum) ──────────────────────── */

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumStaffStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumStaffStatus.Types status;

    @Column(name = SchemaColumnConstantName.C_STAFF_CATEGORY, length = 50)
    private String staffCategory;

    @Column(name = SchemaColumnConstantName.C_JOB_TITLE, length = 100)
    private String jobTitle;

    @Column(name = SchemaColumnConstantName.C_GRADE, length = 50)
    private String grade;

    @Column(name = SchemaColumnConstantName.C_SERVICE, length = 100)
    private String service;

    @Column(name = SchemaColumnConstantName.C_SITE, length = 100)
    private String site;

    @Column(name = SchemaColumnConstantName.C_MANAGER)
    private Long managerId;

    /* ── Criteria #5 : organisational segment ────────────────── */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_DEPARTMENT, length = 100)
    private String department;

    /* ==================================================================
     * Employment / contract
     * ================================================================== */

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_HIRE_DATE)
    private LocalDate hireDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_CONTRACT_START_DATE)
    private LocalDate contractStartDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_CONTRACT_END_DATE)
    private LocalDate contractEndDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_PROBATION_END_DATE)
    private LocalDate probationEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CONTRACT_TYPE,
            length = IEnumContractType.STR_ENUM_SIZE)
    private IEnumContractType.Types contractType;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_WORKLOAD,
            length = IEnumWorkload.STR_ENUM_SIZE)
    private IEnumWorkload.Types workload;

    @Column(name = SchemaColumnConstantName.C_WEEKLY_HOURS)
    private Double weeklyHours;

    @Column(name = SchemaColumnConstantName.C_FTE)
    private Double fte;

    @Column(name = SchemaColumnConstantName.C_WORK_SCHEDULE, length = 100)
    private String workSchedule;

    @Column(name = SchemaColumnConstantName.C_REMAINING_LEAVE_DAYS)
    private Integer remainingLeaveDays;

    /* ==================================================================
     * Teaching / academic profile — main subject (write + read)
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_MAIN_SUBJECT, length = SchemaConstantSize.CODE)
    private String mainSubject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_MAIN_SUBJECT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_STAFF_REF_MAIN_SUBJECT)
    )
    private Subject mainSubjectRef;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_STAFF_SECONDARY_SUBJECTS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STAFF,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SEC_SUBJECTS_REF_STAFF)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_SUBJECT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SEC_SUBJECTS_REF_SUBJECT))
    )
    private List<Subject> secondarySubjects;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_STAFF_TEACHING_LEVELS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STAFF,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LEVELS_REF_STAFF)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_SCHOOL_LEVEL,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LEVELS_REF_SCHOOL_LEVEL))
    )
    private List<SchoolLevel> teachingLevels;

    @ElementCollection
    @CollectionTable(
            name = SchemaTableConstantName.T_STAFF_LANGUAGES,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STAFF,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LANGUAGES_REF_STAFF))
    )
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_LANGUAGE, length = IEnumLanguage.STR_ENUM_SIZE)
    private List<IEnumLanguage.Types> languages;

    @ElementCollection
    @CollectionTable(
            name = SchemaTableConstantName.T_STAFF_CERTIFICATIONS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STAFF,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_CERTIFS_REF_STAFF))
    )
    @Column(name = SchemaColumnConstantName.C_CERTIFICATION, length = 200)
    private List<String> certifications;

    @ElementCollection
    @CollectionTable(
            name = SchemaTableConstantName.T_STAFF_SKILLS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STAFF,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SKILLS_REF_STAFF))
    )
    @Column(name = SchemaColumnConstantName.C_SKILL, length = 100)
    private List<String> skills;

    @ElementCollection
    @CollectionTable(
            name = SchemaTableConstantName.T_STAFF_QUALIFICATIONS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STAFF,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_QUALIFS_REF_STAFF))
    )
    @Column(name = SchemaColumnConstantName.C_QUALIFICATION, length = 200)
    private List<String> qualifications;

    @ElementCollection
    @CollectionTable(
            name = SchemaTableConstantName.T_STAFF_TRAININGS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STAFF,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TRAININGS_REF_STAFF))
    )
    @Column(name = SchemaColumnConstantName.C_TRAINING, length = 200)
    private List<String> trainings;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;

    /* ==================================================================
     * IImageEntity
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_IMAGE_PATH)
    private String imagePath;

    /* ==================================================================
     * IFileEntity : SecondaryTable / T_STAFF_FILE
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_FILE_NAME,
            table = SchemaTableConstantName.T_STAFF_FILE)
    private String fileName;

    @Column(name = SchemaColumnConstantName.C_ORIGINAL_FILE_NAME,
            table = SchemaTableConstantName.T_STAFF_FILE)
    private String originalFileName;

    @ColumnDefault("'NA'")
    @Column(name = SchemaColumnConstantName.C_PATH,
            table = SchemaTableConstantName.T_STAFF_FILE)
    private String path;

    @Column(name = SchemaColumnConstantName.C_EXTENSION,
            table = SchemaTableConstantName.T_STAFF_FILE)
    private String extension;

    @Column(name = SchemaColumnConstantName.C_TYPE,
            table = SchemaTableConstantName.T_STAFF_FILE)
    private String type;

    @ElementCollection
    @CollectionTable(
            name = SchemaTableConstantName.T_STAFF_FILE_TAGS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.STAFF,
                    referencedColumnName = SchemaColumnConstantName.C_ID,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TAGS_REF_STAFF_FILE))
    )
    @Column(name = SchemaColumnConstantName.C_TAG_OWNER)
    private List<String> tags;

    /* ==================================================================
     * IMultiFileEntity
     * ================================================================== */

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(
            name = SchemaColumnConstantName.C_STAFF,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_STAFF)
    )
    private List<StaffLinkedFile> additionalFiles;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_STAFF_INCIDENTS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_STAFF_ID,
                    referencedColumnName = SchemaColumnConstantName.C_ID,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_STAFF_INCIDENT_REF_STAFF)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_INCIDENT_ID,
                    referencedColumnName = SchemaColumnConstantName.C_ID,
                    unique = true,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_STAFF_INCIDENT_REF_INCIDENT))
    )
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Incident> incidents = new ArrayList<>();
}