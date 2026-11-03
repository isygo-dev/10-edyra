package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ADMISSION_PROSPECT,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_TENANT_COHORT,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_COHORT),
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_SOURCE_CAMPAIGN,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SOURCE
                                + "," + SchemaColumnConstantName.C_CAMPAIGN)
        })
public class AdmissionProspect extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "admission_prospect_seq_generator",
            sequenceName = "admission_prospect_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "admission_prospect_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_COHORT, length = 50, nullable = false, updatable = false)
    private String cohort;

    @Column(name = SchemaColumnConstantName.C_SOURCE, length = 100, nullable = false, updatable = false)
    private String source;

    @Column(name = SchemaColumnConstantName.C_CAMPAIGN, length = 100, nullable = false, updatable = false)
    private String campaign;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_INQUIRY_DATE, nullable = false, updatable = false)
    private LocalDate inquiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ADMISSION_STAGE, length = 20, nullable = false)
    private IEnumAdmissionStage currentStage;

    @Column(name = SchemaColumnConstantName.C_APPLICANT_NAME, length = 120)
    private String applicantName;

    @Column(name = SchemaColumnConstantName.C_CONTACT_EMAIL, length = 160)
    private String contactEmail;

    @Column(name = SchemaColumnConstantName.C_CONTACT_PHONE, length = 30)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CONTACT_PREFERENCE, length = 10, nullable = false)
    @Builder.Default
    private IEnumAdmissionContactPreference contactPreference = IEnumAdmissionContactPreference.NONE;

    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_CONTACT_CONSENT, nullable = false)
    @Builder.Default
    private Boolean contactConsent = false;

    @Column(name = SchemaColumnConstantName.C_CONSENT_DATE)
    private LocalDateTime consentDate;
}
