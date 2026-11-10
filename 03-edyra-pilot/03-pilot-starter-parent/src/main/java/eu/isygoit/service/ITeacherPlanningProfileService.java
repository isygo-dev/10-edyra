package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.TeacherPlanningProfile;

public interface ITeacherPlanningProfileService
        extends ICrudTenantServiceOperations<Long, TeacherPlanningProfile> {
}
