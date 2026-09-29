package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AnswerDto;
import eu.isygoit.dto.data.AnswerMinDto;

public interface AnswerServiceApi extends IMappedCrudApi<Long, AnswerMinDto, AnswerDto> {
}