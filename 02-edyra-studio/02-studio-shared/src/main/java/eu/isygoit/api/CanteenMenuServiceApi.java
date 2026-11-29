package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.dto.data.CanteenMenuMinDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

public interface CanteenMenuServiceApi extends IMappedCrudApi<Long, CanteenMenuMinDto, CanteenMenuDto> {

    /**
     * Every menu whose meal date belongs to the ISO week (Monday → Sunday)
     * that contains {@code date}. Passing any day of the week is fine — the
     * service normalises to Monday before querying.
     */
    @GetMapping("/week")
    ResponseEntity<List<CanteenMenuMinDto>> findByWeek(
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);
}