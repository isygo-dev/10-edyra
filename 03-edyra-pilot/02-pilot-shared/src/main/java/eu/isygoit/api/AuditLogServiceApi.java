package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AuditLogDto;
import eu.isygoit.dto.data.AuditLogMinDto;

public interface AuditLogServiceApi extends IMappedCrudApi<Long, AuditLogMinDto, AuditLogDto> {
}