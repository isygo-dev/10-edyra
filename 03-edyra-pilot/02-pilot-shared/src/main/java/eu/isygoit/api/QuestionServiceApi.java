package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.QuestionDto;
import eu.isygoit.dto.data.QuestionMinDto;

public interface QuestionServiceApi
        extends IMappedCrudApi<Long, QuestionMinDto, QuestionDto> {
}