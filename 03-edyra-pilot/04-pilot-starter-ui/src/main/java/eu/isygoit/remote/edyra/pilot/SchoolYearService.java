package eu.isygoit.remote.edyra.pilot;

import eu.isygoit.api.SchoolYearMultiFileServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.config.FeignConfig;
import eu.isygoit.dto.data.SchoolYearDto;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(configuration = FeignConfig.class, name = "edyra-pilot-service", contextId = "edyra-pilot-schoolyear", path = "/api/v1/private/schoolyear")
public interface SchoolYearService extends SchoolYearServiceApi, SchoolYearMultiFileServiceApi {

}
