package eu.isygoit.edyra.feign.pilot;

import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(configuration = FeignConfig.class, name = "edyra-pilot-service", contextId = "edyra-pilot-annex", path = "/api/v1/private/annex")
public interface AnnexFeignService extends AnnexServiceApi {

}
