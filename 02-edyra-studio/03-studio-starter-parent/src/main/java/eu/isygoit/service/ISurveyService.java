package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Survey;

public interface ISurveyService extends ICrudTenantServiceOperations<Long, Survey> {
}