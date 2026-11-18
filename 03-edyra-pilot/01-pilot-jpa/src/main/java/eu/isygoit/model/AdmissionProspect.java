package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.enums.IEnumProspectStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A person (or family) interested in enrolling a child: one row of the admission pipeline.
 *
 * <p>The pipeline stage and the status ({@code OPEN} / {@code CONVERTED} / {@code LOST}) are moved by the
 * workflow of the service only, never by a plain update; every stage change leaves a row in
 * {@link AdmissionProspectStageHistory}. The consent snapshot is the latest state of the
 * {@link AdmissionProspectConsentEvent} trail. A prospect is unique per cohort, e-mail and name, so that
 * brothers and sisters sharing the same guardian e-mail can apply to the same cohort.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_ADMISSION_PROSPECT,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaIndexConstantName.UQ_ADMISSION_PROSPECT_TENANT_COHORT_EMAIL,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_COHORT,
                                SchemaColumnConstantName.C_CONTACT_EMAIL,
                                SchemaColumnConstantName.C_FIRST_NAME,
                                SchemaColumnConstantName.C_LAST_NAME
                        })
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_TENANT_COHORT,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_COHORT),
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_SOURCE_CAMPAIGN,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SOURCE
                                + "," + SchemaColumnConstantName.C_CAMPAIGN),
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_TENANT_EMAIL,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_CONTACT_EMAIL),
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_TENANT_STAGE,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_ADMISSION_STAGE),
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_TENANT_INQUIRY_DATE,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_INQUIRY_DATE),
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_TENANT_GROUP,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_GROUP_ID)
        })
public class AdmissionProspect extends AuditableEntity<Long> implements IStatusAssignable<IEnumProspectStatus.Types>,
        ITenantAssignable {

    // ---------- identity ----------
    @Id
    @EqualsAndHashCode.Include
    @SequenceGenerator(name = "admission_prospect_seq_generator",
            sequenceName = "admission_prospect_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "admission_prospect_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    // ---------- group linkage (null => individual inquiry) ----------
    @Column(name = SchemaColumnConstantName.C_GROUP_ID)
    private Long groupId;

    // ---------- origin / campaign ----------
    @Criteria(5)
    @Column(name = SchemaColumnConstantName.C_COHORT, length = 50, nullable = false)
    private String cohort;

    @Criteria(6)
    @Column(name = SchemaColumnConstantName.C_SOURCE, length = 100, nullable = false)
    private String source;

    @Criteria(7)
    @Column(name = SchemaColumnConstantName.C_CAMPAIGN, length = 100, nullable = false)
    private String campaign;

    @Column(name = SchemaColumnConstantName.C_INTAKE, length = 30)
    private String intake;

    @Criteria(11)
    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_INQUIRY_DATE, nullable = false)
    private LocalDate inquiryDate;

    // ---------- person ----------
    @Criteria(2)
    @Column(name = SchemaColumnConstantName.C_FIRST_NAME, length = 80, nullable = false)
    private String firstName;

    @Criteria(1)
    @Column(name = SchemaColumnConstantName.C_LAST_NAME, length = 80, nullable = false)
    private String lastName;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_DATE_OF_BIRTH)
    private LocalDate dateOfBirth;

    @Criteria(13)
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_GENDER, length = 20)
    private IEnumGender.Types gender;

    @Criteria(3)
    @Column(name = SchemaColumnConstantName.C_CONTACT_EMAIL, length = 160)
    private String contactEmail;

    @Criteria(4)
    @Column(name = SchemaColumnConstantName.C_CONTACT_PHONE, length = 30)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CONTACT_PREFERENCE, length = 20, nullable = false)
    @Builder.Default
    private IEnumAdmissionContactPreference.Types contactPreference =
            IEnumAdmissionContactPreference.Types.NONE;

    // ---------- pipeline ----------
    @Criteria(8)
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ADMISSION_STAGE, length = 20, nullable = false)
    private IEnumAdmissionStage.Types currentStage;

    @Criteria(9)
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = 20, nullable = false)
    @Builder.Default
    private IEnumProspectStatus.Types status = IEnumProspectStatus.Types.OPEN;

    /**
     * Business code of the {@link SchoolLevel} the prospect applies to.
     */
    @Criteria(14)
    @Column(name = SchemaColumnConstantName.C_INTENDED_LEVEL, length = SchemaConstantSize.CODE)
    private String intendedLevel;

    /**
     * Business code of the {@link Staff} member in charge of the follow-up.
     */
    @Criteria(10)
    @Column(name = SchemaColumnConstantName.C_OWNER, length = SchemaConstantSize.CODE)
    private String owner;

    @Criteria(12)
    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_NEXT_FOLLOW_UP_DATE)
    private LocalDate nextFollowUpDate;

    @Criteria(15)
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_LOST_REASON, length = 30)
    private IEnumProspectLostReason.Types lostReason;

    @Column(name = SchemaColumnConstantName.C_LOST_DATE)
    private LocalDateTime lostDate;

    @Column(name = SchemaColumnConstantName.C_CONVERTED_STUDENT_ID)
    private Long convertedStudentId;

    /**
     * Business code of the {@link Enrollment} created (or linked) by the conversion.
     */
    @Column(name = SchemaColumnConstantName.C_CONVERTED_ENROLLMENT, length = SchemaConstantSize.CODE)
    private String convertedEnrollment;

    @Column(name = SchemaColumnConstantName.C_CONVERSION_DATE)
    private LocalDateTime conversionDate;

    // ---------- consent (latest snapshot; full trail in ConsentEvent) ----------
    @Criteria(16)
    @ColumnDefault("false")
    @Column(name = SchemaColumnConstantName.C_CONTACT_CONSENT, nullable = false)
    @Builder.Default
    private Boolean contactConsent = false;

    @Column(name = SchemaColumnConstantName.C_CONSENT_DATE)
    private LocalDateTime consentDate;

    // ---------- free text ----------
    @Column(name = SchemaColumnConstantName.C_NOTES, length = 2000)
    private String notes;

    // ---------- helper ----------
    @Transient
    public String getFullName() {
        String f = firstName == null ? "" : firstName;
        String l = lastName == null ? "" : lastName;
        return (f + " " + l).trim();
    }
}
