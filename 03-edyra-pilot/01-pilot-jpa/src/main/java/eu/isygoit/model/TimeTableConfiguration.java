package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.ZoneId;

import static eu.isygoit.model.schema.SchemaColumnConstantName.C_SITE_SCOPE_KEY;

/**
 * Date-independent weekly timetable settings for a school year and, optionally, a school site.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_TIME_TABLE_CONFIGURATION,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TIME_TABLE_CONFIG_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TIME_TABLE_CONFIG_YEAR_SITE_SCOPE,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_SCHOOL_YEAR,
                                C_SITE_SCOPE_KEY
                        })
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_TIME_TABLE_CONFIG_YEAR,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SCHOOL_YEAR)
        })
public class TimeTableConfiguration extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "timetable_configuration_seq_generator",
            sequenceName = "timetable_configuration_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_configuration_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            length = SchemaConstantSize.CODE, nullable = false)
    private String schoolYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIME_TABLE_CONFIG_REF_YEAR))
    private SchoolYear schoolYearRef;

    @Column(name = SchemaColumnConstantName.C_SITE, length = SchemaConstantSize.CODE)
    private String site;

    @Column(name = C_SITE_SCOPE_KEY, nullable = false, length = SchemaConstantSize.CODE + 5)
    private String siteScopeKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SITE,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIME_TABLE_CONFIG_REF_SITE))
    private SchoolSite siteRef;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_TIMEZONE,
            length = SchemaConstantSize.TIMEZONE, nullable = false)
    private String timeZone;

    @Min(1)
    @Max(1440)
    @NotNull
    @Column(name = SchemaColumnConstantName.C_SLOT_DURATION_MINUTES, nullable = false)
    private Integer slotDurationMinutes;

    /**
     * Demand level of the timetable generation, 1 (flexible) to 4 (strict); empty means the balanced level 2.
     */
    @Min(1)
    @Max(4)
    @Column(name = SchemaColumnConstantName.C_GENERATION_LEVEL)
    private Integer generationLevel;

    /**
     * When true the search is reproducible (same data, same timetable) but less effective; empty means false.
     */
    @Column(name = SchemaColumnConstantName.C_GENERATION_REPRODUCIBLE)
    private Boolean generationReproducible;

    /**
     * Plan core load metric of the teachers' daily limit: TICKS, NET_TICKS or NET_TICKS_SPLIT; empty means the
     * deployment default (TICKS). Lessons carry no breaks, so the three metrics give the same limit today.
     */
    @Column(name = "teacher_load_metric", length = 20)
    private String teacherLoadMetric;

    @Min(1)
    @Column(name = SchemaColumnConstantName.C_MAX_DAILY_ASSESSMENTS)
    private Integer maxDailyAssessments;

    @AssertTrue(message = "timeZone must be a valid IANA zone id")
    public boolean isTimeZoneValid() {
        if (timeZone == null || timeZone.isBlank()) {
            return false;
        }
        return ZoneId.getAvailableZoneIds().contains(timeZone);
    }

    @PrePersist
    @PreUpdate
    private void updateSiteScopeKey() {
        this.siteScopeKey = site == null ? "SCHOOL" : "SITE:" + site;
    }

    public void setSite(String site) {
        this.site = site;
        this.siteScopeKey = site == null ? "SCHOOL" : "SITE:" + site;
    }

}
