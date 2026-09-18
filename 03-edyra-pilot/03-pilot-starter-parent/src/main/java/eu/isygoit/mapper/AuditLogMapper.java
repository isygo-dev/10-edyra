package eu.isygoit.mapper;

import eu.isygoit.dto.data.AuditLogDto;
import eu.isygoit.model.AuditLog;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link AuditLog} ↔ {@link AuditLogDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AuditLogMapper extends EntityMapper<AuditLog, AuditLogDto> {
}