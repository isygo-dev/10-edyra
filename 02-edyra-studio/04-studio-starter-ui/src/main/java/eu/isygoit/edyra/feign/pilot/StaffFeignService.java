package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

/**
 * Feign client for the Staff module of the edyra-studio service.
 * <p>
 * Mirrors {@link InstitutionFeignService} for consistency across the studio domain.
 * Exposes the full facade surface: CRUD + Image + File + MultiFile.
 */
@Profile("dev")
@FeignClient(
        configuration = FeignConfig.class,
        name = "edyra-studio-service",
        contextId = "edyra-studio-staff",
        path = "/api/v1/private/staff"
)
public interface StaffFeignService extends StaffFacadeServiceApi {
}