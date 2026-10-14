package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.dto.data.StudentLocationDto;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Student;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.service.IStudentService;
import eu.isygoit.util.CityCoordinates;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD service implementation for {@link Student}.
 * <p>
 * Mirrors {@link InstitutionService} for consistency across the pilot domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = StudentRepository.class)
public class StudentService
        extends CodeAssignableTenantService<Long, Student, StudentRepository>
        implements IStudentService {

    @Override
    @Transactional(readOnly = true)
    public List<StudentLocationDto> findLocations(String tenant) {
        return repository().findLocationsByTenant(tenant).stream()
                .map(view -> {
                    CityCoordinates.Position position = CityCoordinates.find(view.getCity()).orElse(null);
                    return StudentLocationDto.builder()
                            .id(view.getId())
                            .code(view.getCode())
                            .firstName(view.getFirstName())
                            .lastName(view.getLastName())
                            .address(view.getAddress())
                            .city(view.getCity() == null ? null : view.getCity().trim())
                            .postalCode(view.getPostalCode())
                            .country(view.getCountry())
                            .status(view.getStatus())
                            .latitude(position == null ? null : position.latitude())
                            .longitude(position == null ? null : position.longitude())
                            .build();
                })
                .toList();
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Student.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("STU")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}