package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.*;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import eu.isygoit.annotation.Criteria;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_REGULATION,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_REGULATION_RESOLUTION,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_CATEGORY,
                                SchemaColumnConstantName.C_KEY,
                                SchemaColumnConstantName.C_SCOPE_TYPE,
                                SchemaColumnConstantName.C_SCOPE_REF,
                                SchemaColumnConstantName.C_EFFECTIVE_FROM
                        }),
                @UniqueConstraint(name = SchemaUcConstantName.UC_REGULATION_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class Regulation extends AuditableEntity<Long>
        implements ITenantAssignable,
        ICodeAssignable,
        IStatusAssignable<IEnumEnabledBinaryStatus.Types> {

    @Id
    @SequenceGenerator(name = "regulation_seq_generator",
            sequenceName = "regulation_sequence",
            allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "regulation_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT,
            updatable = false,
            nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    // ─── Identification ────────────────────────────────────────────

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY, length = IEnumRegulationCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumRegulationCategory.Types category;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_KEY,
            length = SchemaConstantSize.KEY,
            nullable = false)
    private String key;

    // ─── Execution mode ────────────────────────────────────────────

    @Criteria
    @Builder.Default
    @ColumnDefault("'VALUE'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_MODE, length = IEnumRegulationMode.STR_ENUM_SIZE, nullable = false)
    private IEnumRegulationMode.Types mode = IEnumRegulationMode.Types.VALUE;

    // ─── VALUE mode (typed scalar) ─────────────────────────────────

    @Builder.Default
    @ColumnDefault("'STRING'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_VALUE_TYPE, length = IEnumRegulationValueType.STR_ENUM_SIZE)
    private IEnumRegulationValueType.Types valueType = IEnumRegulationValueType.Types.STRING;

    @Lob
    @Column(name = SchemaColumnConstantName.C_VALUE)
    private String value;

    // ─── SCRIPT mode (sandboxed expression) ────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_SCRIPT_LANGUAGE,
            length = IEnumScriptLanguage.STR_ENUM_SIZE)
    private IEnumScriptLanguage.Types scriptLanguage;

    @Lob
    @Column(name = SchemaColumnConstantName.C_SCRIPT)
    private String script;

    @Column(name = SchemaColumnConstantName.C_INPUT_TYPE,
            length = SchemaConstantSize.FQN)
    private String inputType;

    @Column(name = SchemaColumnConstantName.C_OUTPUT_TYPE,
            length = SchemaConstantSize.FQN)
    private String outputType;

    @Column(name = SchemaColumnConstantName.C_SCRIPT_HASH,
            length = SchemaConstantSize.HASH)
    private String scriptHash;

    // ─── Scope (cascade resolution) ────────────────────────────────

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_SCOPE_TYPE,
            length = IEnumRegulationScopeType.STR_ENUM_SIZE,
            nullable = false)
    @ColumnDefault("'TENANT'")
    @Builder.Default
    private IEnumRegulationScopeType.Types scopeType = IEnumRegulationScopeType.Types.TENANT;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SCOPE_REF,
            length = SchemaConstantSize.CODE)
    private String scopeRef;

    // ─── Temporal versioning ───────────────────────────────────────

    @Criteria
    @Column(name = SchemaColumnConstantName.C_EFFECTIVE_FROM)
    private LocalDate effectiveFrom;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_EFFECTIVE_TO)
    private LocalDate effectiveTo;

    // ─── Metadata ──────────────────────────────────────────────────

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Criteria
    @Builder.Default
    @ColumnDefault("'ENABLED'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, nullable = false)
    private IEnumEnabledBinaryStatus.Types status = IEnumEnabledBinaryStatus.Types.ENABLED;
}