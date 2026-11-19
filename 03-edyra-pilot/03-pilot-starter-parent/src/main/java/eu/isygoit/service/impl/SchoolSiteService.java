package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.SchoolSite;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.SchoolSiteRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = SchoolSiteRepository.class)
public class SchoolSiteService
        extends CodeAssignableTenantService<Long, SchoolSite, SchoolSiteRepository> {

    @Override
    @Transactional
    public SchoolSite create(String tenant, SchoolSite site) {
        validate(site);
        return super.create(tenant, site);
    }

    @Override
    @Transactional
    public SchoolSite update(String tenant, SchoolSite site) {
        validate(site);
        return super.update(tenant, site);
    }

    private void validate(SchoolSite site) {
        try {
            ZoneId.of(site.getTimeZone());
        } catch (DateTimeException | NullPointerException exception) {
            throw new BadRequestException("A valid time-zone identifier is required.");
        }
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(SchoolSite.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SITE")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
