package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.dto.data.IncidentMinDto;
import eu.isygoit.enums.IncidentOwnerType;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface IncidentServiceApi extends IMappedCrudApi<Long, IncidentMinDto, IncidentDto> {

    @PostMapping(path = "/related/{ownerType}/{ownerId}")
    ResponseEntity<IncidentDto> createRelated(
            @PathVariable("ownerType") IncidentOwnerType.Types ownerType,
            @PathVariable("ownerId") Long ownerId,
            @Valid @RequestBody IncidentDto incident);
}