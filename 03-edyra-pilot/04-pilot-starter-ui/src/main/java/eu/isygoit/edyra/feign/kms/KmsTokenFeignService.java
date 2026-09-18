package eu.isygoit.edyra.feign.kms;


import eu.isygoit.config.FeignConfig;
import eu.isygoit.service.TokenServiceApi;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * The interface Kms token service.
 */
@FeignClient(configuration = FeignConfig.class, name = "key-service", contextId = "edyra-studio-token", path = "/api/v1/private/token")
public interface KmsTokenFeignService extends TokenServiceApi {

}
