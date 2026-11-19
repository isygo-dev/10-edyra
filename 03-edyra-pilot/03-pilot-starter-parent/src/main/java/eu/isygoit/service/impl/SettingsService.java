package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.config.JwtProperties;
import eu.isygoit.model.Settings;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.SettingsRepository;
import eu.isygoit.service.ISettingsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = SettingsRepository.class)
public class SettingsService
        extends CrudTenantService<Long, Settings, SettingsRepository>
        implements ISettingsService {

    private final JwtProperties jwtProperties;

    public SettingsService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }
}