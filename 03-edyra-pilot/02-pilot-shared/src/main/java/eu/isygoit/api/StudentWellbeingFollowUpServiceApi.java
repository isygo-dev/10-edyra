package eu.isygoit.api;

import eu.isygoit.dto.data.AttendanceFollowUpPolicyDto;
import eu.isygoit.dto.data.RepeatedAttendanceAlertDto;
import eu.isygoit.dto.data.WellbeingFollowUpActionCreateDto;
import eu.isygoit.dto.data.WellbeingFollowUpActionDto;
import eu.isygoit.dto.data.WellbeingFollowUpCreateDto;
import eu.isygoit.dto.data.WellbeingFollowUpDto;
import eu.isygoit.dto.data.WellbeingFollowUpResolveDto;
import eu.isygoit.dto.data.WellbeingFollowUpUpdateDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

public interface StudentWellbeingFollowUpServiceApi {

    @GetMapping("/policies")
    ResponseEntity<List<AttendanceFollowUpPolicyDto>> listPolicies();

    @PostMapping("/policies")
    ResponseEntity<AttendanceFollowUpPolicyDto> createPolicy(@RequestBody AttendanceFollowUpPolicyDto request);

    @PostMapping("/policies/{id}/submit")
    ResponseEntity<AttendanceFollowUpPolicyDto> submitPolicy(@PathVariable("id") Long id);

    @PostMapping("/policies/{id}/approve")
    ResponseEntity<AttendanceFollowUpPolicyDto> approvePolicy(@PathVariable("id") Long id);

    @GetMapping("/repetitions")
    ResponseEntity<List<RepeatedAttendanceAlertDto>> searchRepetitions(
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "classCode", required = false) String classCode,
            @RequestParam(name = "status", required = false) IEnumAttendanceStatus.Types status);

    @GetMapping("/cases")
    ResponseEntity<List<WellbeingFollowUpDto>> searchCases(
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "classCode", required = false) String classCode,
            @RequestParam(name = "status", required = false) IEnumWellbeingFollowUpStatus.Types status);

    @PostMapping("/cases")
    ResponseEntity<WellbeingFollowUpDto> createCase(@RequestBody WellbeingFollowUpCreateDto request);

    @PutMapping("/cases/{id}")
    ResponseEntity<WellbeingFollowUpDto> updateCase(@PathVariable("id") Long id,
                                                    @RequestBody WellbeingFollowUpUpdateDto request);

    @PostMapping("/cases/{id}/actions")
    ResponseEntity<WellbeingFollowUpActionDto> addAction(@PathVariable("id") Long id,
                                                         @RequestBody WellbeingFollowUpActionCreateDto request);

    @PostMapping("/cases/{id}/resolve")
    ResponseEntity<WellbeingFollowUpDto> resolveCase(@PathVariable("id") Long id,
                                                     @RequestBody WellbeingFollowUpResolveDto request);
}
