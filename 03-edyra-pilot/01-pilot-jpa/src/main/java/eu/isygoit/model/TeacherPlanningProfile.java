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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_TEACHER_PLANNING_PROFILE,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TEACHER_PLANNING_PROFILE_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TEACHER_PLANNING_PROFILE_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TEACHER_PLANNING_PROFILE_YEAR,
                        columnNames = {SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_TEACHER_CODE,
                                SchemaColumnConstantName.C_SCHOOL_YEAR})
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_TEACHER_PLANNING_PROFILE_TENANT_YEAR,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_SCHOOL_YEAR),
                @Index(name = SchemaIndexConstantName.IDX_TEACHER_PLANNING_PROFILE_TEACHER,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_TEACHER_CODE)
        })
public class TeacherPlanningProfile extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "teacher_planning_profile_seq_generator",
            sequenceName = "teacher_planning_profile_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "teacher_planning_profile_seq_generator")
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
    @Column(name = SchemaColumnConstantName.C_TEACHER_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TEACHER_CODE,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_PLANNING_PROFILE_REF_TEACHER))
    private Teacher teacherRef;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, length = SchemaConstantSize.CODE, nullable = false)
    private String schoolYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_PLANNING_PROFILE_REF_YEAR))
    private SchoolYear schoolYearRef;

    @Min(1)
    @Column(name = SchemaColumnConstantName.C_MAX_WEEKLY_MINUTES)
    private Integer maxWeeklyMinutes;

    @Min(1)
    @Column(name = SchemaColumnConstantName.C_MAX_DAILY_MINUTES)
    private Integer maxDailyMinutes;

    @Min(1)
    @Column(name = SchemaColumnConstantName.C_MAX_DAYS_PER_WEEK)
    private Integer maxDaysPerWeek;

    @Min(1)
    @Column(name = SchemaColumnConstantName.C_MAX_CONSECUTIVE_SESSIONS)
    private Integer maxConsecutiveSessions;

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @BatchSize(size = 64)
    @CollectionTable(
            name = SchemaTableConstantName.T_TEACHER_PLANNING_WORKING_DAYS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_TEACHER_PLANNING_PROFILE,
                    foreignKey = @ForeignKey(
                            name = SchemaFkConstantName.FK_TEACHER_PLANNING_WORKING_DAYS_REF_PROFILE)))
    @ToString.Exclude
    private Set<TeacherWorkingDay> workingDays = new LinkedHashSet<>();

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @BatchSize(size = 64)
    @CollectionTable(
            name = SchemaTableConstantName.T_TEACHER_PLANNING_WEEKLY_RULES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_TEACHER_PLANNING_PROFILE,
                    foreignKey = @ForeignKey(
                            name = SchemaFkConstantName.FK_TEACHER_PLANNING_WEEKLY_RULES_REF_PROFILE)))
    @ToString.Exclude
    private Set<TeacherWeeklyTimeRule> weeklyRules = new LinkedHashSet<>();

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @BatchSize(size = 64)
    @CollectionTable(
            name = SchemaTableConstantName.T_TEACHER_PLANNING_DATED_UNAVAILABILITIES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_TEACHER_PLANNING_PROFILE,
                    foreignKey = @ForeignKey(
                            name = SchemaFkConstantName.FK_TEACHER_PLANNING_DATED_UNAVAIL_REF_PROFILE)))
    @ToString.Exclude
    private Set<TeacherDatedUnavailability> datedUnavailabilities = new LinkedHashSet<>();

    @AssertTrue(message = "teacher planning profile limits and schedule rules must be valid")
    public boolean isPlanningProfileValid() {
        if (maxDaysPerWeek != null && maxDaysPerWeek > 7) {
            return false;
        }
        if (!validWorkingDays() || !validWeeklyRules() || !validDatedUnavailabilities()) {
            return false;
        }
        return true;
    }

    private boolean validWorkingDays() {
        Set<String> seen = new HashSet<>();
        for (TeacherWorkingDay day : workingDays == null ? Set.<TeacherWorkingDay>of() : workingDays) {
            if (day == null || !validWeekPattern(day.getWeekPattern())
                    || day.getDayOfWeek() == null || day.getWorking() == null
                    || !seen.add(day.getWeekPattern() + ":" + day.getDayOfWeek())) {
                return false;
            }
        }
        return true;
    }

    private boolean validWeeklyRules() {
        for (TeacherWeeklyTimeRule rule : weeklyRules == null ? Set.<TeacherWeeklyTimeRule>of() : weeklyRules) {
            if (rule == null || !validWeekPattern(rule.getWeekPattern()) || rule.getDayOfWeek() == null
                    || rule.getType() == null || rule.getStartTime() == null || rule.getEndTime() == null
                    || !rule.getStartTime().isBefore(rule.getEndTime())
                    || (rule.getType() == TeacherWeeklyTimeRule.Type.PREFERRED && rule.getWeight() == null)
                    || (rule.getType() == TeacherWeeklyTimeRule.Type.UNAVAILABLE && rule.getWeight() != null)) {
                return false;
            }
        }
        return true;
    }

    private boolean validDatedUnavailabilities() {
        for (TeacherDatedUnavailability period : datedUnavailabilities == null
                ? Set.<TeacherDatedUnavailability>of() : datedUnavailabilities) {
            if (period == null || period.getDateFrom() == null || period.getDateUntil() == null
                    || period.getDateFrom().isAfter(period.getDateUntil())
                    || (period.getStartTime() == null) != (period.getEndTime() == null)
                    || (period.getStartTime() != null && !period.getStartTime().isBefore(period.getEndTime()))) {
                return false;
            }
        }
        return true;
    }

    private boolean validWeekPattern(String weekPattern) {
        return "DEFAULT".equals(weekPattern) || "A".equals(weekPattern) || "B".equals(weekPattern);
    }
}
