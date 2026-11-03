package eu.isygoit.controller;

import eu.isygoit.api.StudentWellbeingFollowUpServiceApi;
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
import eu.isygoit.service.StudentWellbeingFollowUpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path = "/api/v1/private/student-wellbeing-follow-ups")
//@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN')")
public class StudentWellbeingFollowUpController implements StudentWellbeingFollowUpServiceApi {

    private final StudentWellbeingFollowUpService service;

    @Autowired
    public StudentWellbeingFollowUpController(StudentWellbeingFollowUpService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<List<AttendanceFollowUpPolicyDto>> listPolicies() {
        return ResponseEntity.ok(service.listPolicies());
    }

    @Override
    public ResponseEntity<AttendanceFollowUpPolicyDto> createPolicy(
            @RequestBody AttendanceFollowUpPolicyDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPolicy(request));
    }

    @Override
    public ResponseEntity<AttendanceFollowUpPolicyDto> submitPolicy(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.submitPolicy(id));
    }

    @Override
    public ResponseEntity<AttendanceFollowUpPolicyDto> approvePolicy(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.approvePolicy(id));
    }

    @Override
    public ResponseEntity<List<RepeatedAttendanceAlertDto>> searchRepetitions(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "classCode", required = false) String classCode,
            @RequestParam(name = "status", required = false) IEnumAttendanceStatus.Types status) {
        return ResponseEntity.ok(service.searchRepetitions(from, to, classCode, status));
    }

    @Override
    public ResponseEntity<List<WellbeingFollowUpDto>> searchCases(
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "classCode", required = false) String classCode,
            @RequestParam(name = "status", required = false) IEnumWellbeingFollowUpStatus.Types status) {
        return ResponseEntity.ok(service.searchCases(from, to, classCode, status));
    }

    @Override
    public ResponseEntity<WellbeingFollowUpDto> createCase(@RequestBody WellbeingFollowUpCreateDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createCase(request));
    }

    @Override
    public ResponseEntity<WellbeingFollowUpDto> updateCase(@PathVariable("id") Long id,
                                                           @RequestBody WellbeingFollowUpUpdateDto request) {
        return ResponseEntity.ok(service.updateCase(id, request));
    }

    @Override
    public ResponseEntity<WellbeingFollowUpActionDto> addAction(
            @PathVariable("id") Long id,
            @RequestBody WellbeingFollowUpActionCreateDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addAction(id, request));
    }

    @Override
    public ResponseEntity<WellbeingFollowUpDto> resolveCase(
            @PathVariable("id") Long id,
            @RequestBody WellbeingFollowUpResolveDto request) {
        return ResponseEntity.ok(service.resolveCase(id, request));
    }
}
