package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.TimeTableConfigurationDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface TimeTableConfigurationServiceApi
        extends IMappedCrudApi<Long, TimeTableConfigurationDto, TimeTableConfigurationDto> {

    @GetMapping("/by-scope")
    ResponseEntity<TimeTableConfigurationDto> findByScope(
            @RequestParam("schoolYear") String schoolYear,
            @RequestParam(value = "site", required = false) String site);

    @PutMapping("/aggregate")
    ResponseEntity<TimeTableConfigurationDto> saveAggregate(
            @RequestBody TimeTableConfigurationDto configuration);
}
