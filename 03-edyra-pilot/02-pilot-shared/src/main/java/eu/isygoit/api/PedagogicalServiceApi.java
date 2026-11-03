package eu.isygoit.api;

import eu.isygoit.dto.data.AcademicAssessmentResultCreateDto;
import eu.isygoit.dto.data.AcademicGradingPolicyCreateDto;
import eu.isygoit.dto.data.AcademicGradingPolicyDto;
import eu.isygoit.dto.data.ImprovementActionCreateDto;
import eu.isygoit.dto.data.ImprovementActionDto;
import eu.isygoit.dto.data.ImprovementActionStatusUpdateDto;
import eu.isygoit.dto.data.PedagogicalAssessmentDto;
import eu.isygoit.dto.data.PedagogicalAssessmentCreateDto;
import eu.isygoit.dto.data.PedagogicalReviewDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Pedagogical review", description = "Approved grading, assessment results and aggregate reviews")
public interface PedagogicalServiceApi {

    @GetMapping("/policies")
    List<AcademicGradingPolicyDto> listPolicies();

    @PostMapping("/policies")
    AcademicGradingPolicyDto createPolicy(@RequestBody AcademicGradingPolicyCreateDto request);

    @PostMapping("/policies/{id}/submit")
    AcademicGradingPolicyDto submitPolicy(@PathVariable("id") Long id);

    @PostMapping("/policies/{id}/approve")
    AcademicGradingPolicyDto approvePolicy(@PathVariable("id") Long id);

    @PostMapping("/assessments")
    Long createAssessment(@RequestBody PedagogicalAssessmentCreateDto request);

    @GetMapping("/assessments")
    List<PedagogicalAssessmentDto> listAssessments(@RequestParam("periodCode") String periodCode,
                                                   @RequestParam("schoolLevelCode") String schoolLevelCode,
                                                   @RequestParam("classCode") String classCode,
                                                   @RequestParam("subjectCode") String subjectCode);

    @PostMapping("/assessments/{id}/results")
    int recordResults(@PathVariable("id") Long id, @RequestBody AcademicAssessmentResultCreateDto request);

    @GetMapping("/reviews")
    PedagogicalReviewDto review(@RequestParam("periodCode") String periodCode,
                                @RequestParam("schoolLevelCode") String schoolLevelCode,
                                @RequestParam("classCode") String classCode,
                                @RequestParam("subjectCode") String subjectCode,
                                @RequestParam(name = "comparedPeriodCode", required = false)
                                String comparedPeriodCode);

    @PostMapping("/actions")
    ImprovementActionDto createAction(@RequestBody ImprovementActionCreateDto request);

    @PutMapping("/actions/{id}/status")
    ImprovementActionDto updateActionStatus(@PathVariable("id") Long id,
                                            @RequestBody ImprovementActionStatusUpdateDto request);
}
