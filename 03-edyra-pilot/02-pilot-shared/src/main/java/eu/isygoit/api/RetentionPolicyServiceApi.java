package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.dto.data.RetentionPolicyMinDto;

public interface RetentionPolicyServiceApi extends IMappedCrudApi<Long, RetentionPolicyMinDto, RetentionPolicyDto> {
}