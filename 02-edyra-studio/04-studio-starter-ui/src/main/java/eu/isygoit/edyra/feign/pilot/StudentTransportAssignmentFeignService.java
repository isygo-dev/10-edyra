package eu.isygoit.edyra.feign.studio;

import eu.isygoit.api.StudentTransportAssignmentServiceApi;
import eu.isygoit.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@FeignClient(configuration = FeignConfig.class, name = "edyra-studio-service",
        contextId = "edyra-studio-student-transport-assignment",
        path = "/api/v1/private/student-transport-assignment")
public interface StudentTransportAssignmentFeignService extends StudentTransportAssignmentServiceApi {
}
