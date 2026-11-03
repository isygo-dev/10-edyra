package eu.isygoit.controller;

import eu.isygoit.api.DailyBriefServiceApi;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.DailyBriefDto;
import eu.isygoit.service.DailyBriefService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping(path = "/api/v1/private/daily-brief")
public class DailyBriefController extends ControllerUtils implements DailyBriefServiceApi {

    private final DailyBriefService dailyBriefService;

    @Autowired
    public DailyBriefController(DailyBriefService dailyBriefService) {
        this.dailyBriefService = dailyBriefService;
    }

    @Override
    //@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN')")
    public ResponseEntity<DailyBriefDto> getDailyBrief(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        return ResponseEntity.ok(dailyBriefService.getDailyBrief(
                tenant, date == null ? LocalDate.now() : date));
    }
}
