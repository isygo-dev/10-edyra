package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.QuestionDto;

public interface QuestionServiceApi
        extends IMappedCrudApi<Long, QuestionDto, QuestionDto> {
}