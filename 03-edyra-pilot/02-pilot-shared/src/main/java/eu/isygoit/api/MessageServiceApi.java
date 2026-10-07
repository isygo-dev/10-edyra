package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageMinDto;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

public interface MessageServiceApi extends IMappedCrudApi<Long, MessageMinDto, MessageDto> {

    @GetMapping(path = "/available-profiles", produces = MediaType.APPLICATION_JSON_VALUE)
    List<String> getAvailableProfiles();

    @GetMapping(path = "/available-levels", produces = MediaType.APPLICATION_JSON_VALUE)
    List<String> getAvailableLevels();

    @GetMapping(path = "/available-classes", produces = MediaType.APPLICATION_JSON_VALUE)
    List<String> getAvailableClasses();
}