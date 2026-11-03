package eu.isygoit.controller;

import eu.isygoit.api.AdmissionCampaignAnalysisServiceApi;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto;
import eu.isygoit.dto.data.AdmissionContactUpdateDto;
import eu.isygoit.dto.data.AdmissionProspectCreateDto;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.dto.data.AdmissionStageChangeDto;
import eu.isygoit.service.AdmissionCampaignService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/private/admissions")
//@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN', 'ADMISSIONS', 'COMMUNICATION')")
public class AdmissionCampaignController extends ControllerUtils implements AdmissionCampaignAnalysisServiceApi {

    private final AdmissionCampaignService admissionCampaignService;

    @Override
    public ResponseEntity<AdmissionCampaignAnalysisDto> analyze(LocalDate from, LocalDate to, String cohort) {
        if (from == null || to == null || from.isAfter(to)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(admissionCampaignService.analyze(currentTenant(), from, to, cohort));
    }

    @Override
    public ResponseEntity<AdmissionProspectDto> createProspect(@Valid AdmissionProspectCreateDto request) {
        AdmissionProspectDto created =
                admissionCampaignService.createProspect(currentTenant(), request, currentActor());
        return ResponseEntity.status(201).body(created);
    }

    @Override
    public ResponseEntity<AdmissionProspectDto> getProspect(Long id) {
        return admissionCampaignService.getProspect(currentTenant(), id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<AdmissionProspectDto> updateContact(Long id, @Valid AdmissionContactUpdateDto request) {
        return admissionCampaignService.updateContact(currentTenant(), id, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<AdmissionProspectDto> changeStage(Long id, @Valid AdmissionStageChangeDto request) {
        return admissionCampaignService.changeStage(currentTenant(), id, request.getStage(), currentActor())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private String currentTenant() {
        return requestContextService().getCurrentContext().getSenderTenant();
    }

    private String currentActor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? "system" : authentication.getName();
    }
}
