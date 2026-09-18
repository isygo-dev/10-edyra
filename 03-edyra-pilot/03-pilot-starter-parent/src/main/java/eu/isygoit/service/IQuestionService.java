package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Question;

public interface IQuestionService extends ICrudTenantServiceOperations<Long, Question> {
}