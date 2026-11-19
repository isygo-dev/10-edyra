package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.service.ISchoolClassService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = SchoolClassRepository.class)
public class SchoolClassService
        extends CodeAssignableTenantService<Long, SchoolClass, SchoolClassRepository>
        implements ISchoolClassService {

    @Autowired
    private RoomRepository roomRepository;

    @Override
    @Transactional
    public SchoolClass create(String tenant, SchoolClass schoolClass) {
        validateHomeRoom(tenant, schoolClass);
        return super.create(tenant, schoolClass);
    }

    @Override
    @Transactional
    public SchoolClass update(String tenant, SchoolClass schoolClass) {
        validateHomeRoom(tenant, schoolClass);
        return super.update(tenant, schoolClass);
    }

    private void validateHomeRoom(String tenant, SchoolClass schoolClass) {
        if (schoolClass == null) {
            throw new BadRequestException("A school class is required.");
        }
        if (!StringUtils.hasText(schoolClass.getHomeRoom())) {
            schoolClass.setHomeRoom(null);
            return;
        }
        String roomCode = schoolClass.getHomeRoom().trim();
        if (roomRepository.findByTenantAndCode(tenant, roomCode).isEmpty()) {
            throw new BadRequestException("The selected home room is unavailable for this tenant.");
        }
        schoolClass.setHomeRoom(roomCode);
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(SchoolClass.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SCLS")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}