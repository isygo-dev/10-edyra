package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.CanteenMenu;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.CanteenMenuRepository;
import eu.isygoit.service.ICanteenMenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = CanteenMenuRepository.class)
public class CanteenMenuService extends CodeAssignableTenantService<Long, CanteenMenu, CanteenMenuRepository>
        implements ICanteenMenuService {

    @Override
    public List<CanteenMenu> findByWeek(LocalDate date) {
        if (date == null) {
            return List.of();
        }
        LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);
        return repository().findByMealDateBetweenOrderByMealDateAsc(monday, sunday);
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(CanteenMenu.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("CMN")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
