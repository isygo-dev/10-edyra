package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Parent;
import eu.isygoit.model.Student;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.ParentRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.service.IParentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD service implementation for {@link Parent}.
 * <p>
 * Mirrors {@link InstitutionService} for consistency across the studio domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = ParentRepository.class)
public class ParentService
        extends CodeAssignableTenantService<Long, Parent, ParentRepository>
        implements IParentService {

    @Autowired
    private StudentRepository studentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Student> findChildren(String tenant, Long parentId) {
        return repository().findById(parentId)
                .filter(parent -> parent.getTenant() != null && parent.getTenant().equalsIgnoreCase(tenant))
                .map(Parent::getCode)
                .filter(code -> !code.isBlank())
                .map(code -> studentRepository.findChildrenOfParent(tenant, code))
                .orElse(List.of());
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Parent.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("PRT")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}