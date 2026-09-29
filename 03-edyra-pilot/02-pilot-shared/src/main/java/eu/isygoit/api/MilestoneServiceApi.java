package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.dto.data.MilestoneMinDto;

public interface MilestoneServiceApi
        extends IMappedCrudApi<Long, MilestoneMinDto, MilestoneDto> {
}