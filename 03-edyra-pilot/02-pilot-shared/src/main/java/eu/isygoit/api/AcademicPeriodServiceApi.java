package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodMinDto;

public interface AcademicPeriodServiceApi extends IMappedCrudApi<Long, AcademicPeriodMinDto, AcademicPeriodDto> {
}