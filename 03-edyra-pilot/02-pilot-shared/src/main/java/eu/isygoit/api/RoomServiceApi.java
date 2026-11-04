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

    @GetMapping("/utilization")
    RoomUtilizationReportDto utilization(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) IEnumRoomType.Types type,
            @RequestParam(required = false) String site);
}