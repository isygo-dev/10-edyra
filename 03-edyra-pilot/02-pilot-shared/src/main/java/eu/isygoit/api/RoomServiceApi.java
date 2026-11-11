package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.dto.data.RoomUtilizationReportDto;
import eu.isygoit.enums.IEnumRoomType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

public interface RoomServiceApi extends IMappedCrudApi<Long, RoomMinDto, RoomDto> {

    /**
     * Distinct equipment values declared on the tenant's rooms, trimmed and sorted: feeds the equipment pick-list.
     */
    @GetMapping("/equipment")
    java.util.List<String> equipment();

    @GetMapping("/utilization")
    RoomUtilizationReportDto utilization(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "type", required = false) IEnumRoomType.Types type,
            @RequestParam(value = "site", required = false) String site);
}