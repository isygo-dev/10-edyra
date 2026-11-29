package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.TeacherPlanningProfileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.TeacherPlanningProfileDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.TeacherPlanningProfileMapper;
import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.service.impl.TeacherPlanningProfileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Tag(name = "Teacher planning profiles", description = "Manage teacher availability and workload limits")
@RestController
@RequestMapping(path = "/api/v1/private/teacher-planning-profile")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = TeacherPlanningProfileMapper.class,
        minMapper = TeacherPlanningProfileMapper.class,
        service = TeacherPlanningProfileService.class)
public class TeacherPlanningProfileController
        extends MappedCrudTenantController<Long, TeacherPlanningProfile, TeacherPlanningProfileDto,
        TeacherPlanningProfileDto, TeacherPlanningProfileService>
        implements TeacherPlanningProfileServiceApi {
}
