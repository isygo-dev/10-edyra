package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.util.ArrayList;
import java.util.List;

/**
 * An exact weekly subject demand for one class or one teaching group.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_TEACHING_REQUIREMENT,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TEACHING_REQUIREMENT_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TEACHING_REQUIREMENT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_TEACHING_REQUIREMENT_TENANT_YEAR,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SCHOOL_YEAR),
                @Index(name = SchemaIndexConstantName.IDX_TEACHING_REQUIREMENT_CLASS,
                        columnList = SchemaColumnConstantName.C_SCHOOL_CLASS),
                @Index(name = SchemaIndexConstantName.IDX_TEACHING_REQUIREMENT_GROUP,
                        columnList = SchemaColumnConstantName.C_TEACHING_GROUP)
        })
public class TeachingRequirement extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "teaching_requirement_seq_generator",
            sequenceName = "teaching_requirement_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "teaching_requirement_seq_generator")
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
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHING_REQUIREMENT_REF_YEAR))
    private SchoolYear schoolYearRef;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_CLASS, length = SchemaConstantSize.CODE)
    private String schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_CLASS,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHING_REQUIREMENT_REF_CLASS))
    private SchoolClass schoolClassRef;

    @Column(name = SchemaColumnConstantName.C_TEACHING_GROUP, length = SchemaConstantSize.CODE)
    private String teachingGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TEACHING_GROUP,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHING_REQUIREMENT_REF_GROUP))
    private TeachingGroup teachingGroupRef;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_SUBJECT, length = SchemaConstantSize.CODE, nullable = false)
    private String subject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SUBJECT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHING_REQUIREMENT_REF_SUBJECT))
    private Subject subjectRef;

    @NotNull
    @Min(1)
    @Column(name = SchemaColumnConstantName.C_SESSIONS_PER_WEEK, nullable = false)
    private Integer sessionsPerWeek;

    @NotNull
    @Min(1)
    @Column(name = SchemaColumnConstantName.C_SESSION_DURATION_MINUTES, nullable = false)
    private Integer sessionDurationMinutes;

    @Min(1)
    @Column(name = SchemaColumnConstantName.C_CONSECUTIVE_SLOTS)
    private Integer consecutiveSlots;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PREFERRED_PERIOD, length = 20)
    private PreferredPeriod preferredPeriod;

    @Min(1)
    @Column(name = SchemaColumnConstantName.C_MAX_SESSIONS_PER_DAY)
    private Integer maxSessionsPerDay;

    @Column(name = SchemaColumnConstantName.C_REQUIRED_ROOM_TYPE, length = 50)
    private String requiredRoomType;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_REQUIRES_ACCESSIBLE_ROOM, nullable = false)
    private Boolean requiresAccessibleRoom = false;

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = SchemaTableConstantName.T_TEACHING_REQUIREMENT_ROOM_FEATURES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_TEACHING_REQUIREMENT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_REQUIREMENT_FEATURES_REF_REQUIREMENT)),
            indexes = @Index(name = SchemaIndexConstantName.IDX_REQUIREMENT_ROOM_FEATURES,
                    columnList = SchemaColumnConstantName.C_TEACHING_REQUIREMENT))
    @Column(name = SchemaColumnConstantName.C_REQUIRED_ROOM_FEATURE, length = 100, nullable = false)
    @ToString.Exclude
    private List<String> requiredRoomFeatures = new ArrayList<>();

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = SchemaTableConstantName.T_TEACHING_REQUIREMENT_TEACHERS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_TEACHING_REQUIREMENT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_REQUIREMENT_TEACHERS_REF_REQUIREMENT)))
    @Column(name = SchemaColumnConstantName.C_TEACHER_CODE, length = SchemaConstantSize.CODE, nullable = false)
    @ToString.Exclude
    private List<String> candidateTeacherCodes = new ArrayList<>();

    @AssertTrue(message = "a teaching requirement must target exactly one class or teaching group")
    public boolean isTargetValid() {
        return (schoolClass == null) != (teachingGroup == null);
    }

    @AssertTrue(message = "session limits must not exceed the weekly session count")
    public boolean areSessionLimitsValid() {
        if (sessionsPerWeek == null || sessionsPerWeek < 1) {
            return false;
        }
        return (consecutiveSlots == null || consecutiveSlots <= sessionsPerWeek)
                && (maxSessionsPerDay == null || maxSessionsPerDay <= sessionsPerWeek);
    }

    public enum PreferredPeriod {
        MORNING,
        AFTERNOON
    }
}
