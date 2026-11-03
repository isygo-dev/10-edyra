package eu.isygoit.api;

import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto;
import eu.isygoit.dto.data.AdmissionContactUpdateDto;
import eu.isygoit.dto.data.AdmissionProspectCreateDto;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.dto.data.AdmissionStageChangeDto;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

public interface AdmissionCampaignAnalysisServiceApi {

    @GetMapping(path = "/analysis", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AdmissionCampaignAnalysisDto> analyze(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "cohort", required = false) String cohort);

    @PostMapping(path = "/prospects", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AdmissionProspectDto> createProspect(@RequestBody @Valid AdmissionProspectCreateDto request);

    @GetMapping(path = "/prospects/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AdmissionProspectDto> getProspect(@PathVariable("id") Long id);

    @PutMapping(path = "/prospects/{id}/contact", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AdmissionProspectDto> updateContact(
            @PathVariable("id") Long id, @RequestBody @Valid AdmissionContactUpdateDto request);

    @PostMapping(path = "/prospects/{id}/stage", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AdmissionProspectDto> changeStage(
            @PathVariable("id") Long id, @RequestBody @Valid AdmissionStageChangeDto request);
}
