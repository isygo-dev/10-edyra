package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.AuditLogServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;


@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-pilot-service",
        contextId = "edyra-pilot-auditlog",
        path = "/api/v1/private/audit-log"
)
public interface AuditLogFeignService extends AuditLogServiceApi {
}