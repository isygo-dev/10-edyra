package eu.isygoit.mapper;

import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.model.Subject;
import eu.isygoit.model.SubjectForLevel;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Subject} ↔ {@link SubjectDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SubjectMapper extends EntityMapper<Subject, SubjectDto> {

    /**
     * Propagate the parent's {@code tenant} down to every {@link SubjectForLevel}.
     *
     * <p>{@code SubjectForLevelDto} intentionally has no {@code tenant} field
     * (the value is not user-provided), so MapStruct leaves it {@code null}
     * on the child entities. The DB-level {@code @ColumnDefault} only applies
     * on raw INSERTs, which means updated/soft-merged entities would keep a
     * stale or null tenant. Setting it here keeps parent and children in sync
     * for every save path, regardless of whether the row is new or merged.
     *
     * <p>Only fires when the <b>entity</b> is the target
     * (DTO → Entity direction); the Entity → DTO direction targets
     * {@code SubjectDto}, so it is untouched.
     */
    @AfterMapping
    default void propagateTenantToSubjectForLevels(@MappingTarget Subject subject) {
        if (subject.getTenant() == null || subject.getSubjectForLevels() == null) {
            return;
        }
        subject.getSubjectForLevels().forEach(level -> level.setTenant(subject.getTenant()));
    }
}