package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.util.List;

/**
 * A physical room (classroom, lab, office, …) inside the school.
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful for school administration: {@code code}, {@code name},
 * {@code type}, {@code capacity}, {@code status}.
 * Free-text search over the remaining fields is handled client-side by
 * {@code RoomView.matchesSearch(...)}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ROOM,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_ROOM_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_ROOM_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class Room extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumRoomStatus.Types> {

    @Id
    @SequenceGenerator(name = "room_seq_generator", sequenceName = "room_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "room_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE,
            length = IEnumRoomType.STR_ENUM_SIZE, nullable = false)
    private IEnumRoomType.Types type;

    @Column(name = SchemaColumnConstantName.C_CAPACITY)
    private Integer capacity;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_ACCESSIBLE, nullable = false)
    private Boolean accessible = false;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_FLOOR, length = 50)
    private String floor;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_BUILDING, length = 100)
    private String building;

    @Column(name = SchemaColumnConstantName.C_SITE,
            length = SchemaConstantSize.CODE)
    private String site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SITE,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ROOM_REF_SITE))
    private SchoolSite siteRef;

    @Criteria
    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_HAS_PROJECTOR, nullable = false)
    private Boolean hasProjector = false;

    @Criteria
    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_HAS_WHITEBOARD, nullable = false)
    private Boolean hasWhiteboard = false;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_HAS_WIFI, nullable = false)
    private Boolean hasWiFi = false;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumRoomStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumRoomStatus.Types status;

    @ElementCollection
    @BatchSize(size = 64)
    @CollectionTable(name = SchemaTableConstantName.T_ROOM_EQUIPMENT,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_ROOM))
    @Column(name = SchemaColumnConstantName.C_EQUIPMENT, length = 100)
    private List<String> equipment;

    @Builder.Default
    @ElementCollection
    @BatchSize(size = 64)
    @CollectionTable(name = SchemaTableConstantName.T_ROOM_AVAILABILITY,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_ROOM))
    private List<RoomAvailabilityPeriod> availabilityPeriods = new java.util.ArrayList<>();

    @Builder.Default
    @ElementCollection
    @BatchSize(size = 64)
    @CollectionTable(name = SchemaTableConstantName.T_ROOM_CLOSED_DATES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_ROOM))
    @Column(name = SchemaColumnConstantName.C_CLOSED_DATE, nullable = false)
    private List<java.time.LocalDate> closedDates = new java.util.ArrayList<>();

    @Builder.Default
    @ElementCollection
    @BatchSize(size = 64)
    @CollectionTable(name = SchemaTableConstantName.T_ROOM_SCHOOL_YEAR_CLOSED_DATES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_ROOM))
    private List<RoomSchoolYearClosedDate> schoolYearClosedDates = new java.util.ArrayList<>();
}