package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.dto.data.ReportMinDto;

public interface ReportServiceApi extends IMappedCrudApi<Long, ReportMinDto, ReportDto> {
}