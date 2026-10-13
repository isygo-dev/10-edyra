package eu.isygoit.dto.data;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetDto extends BudgetMinDto {

    private String description;

    // ── Période complète (detail only) ──────────────────────────────
    private LocalDate startDate;
    private LocalDate endDate;

    // ── Rattachement organisationnel (detail only) ──────────────────
    private Long departmentId;
    private Long responsibleId;
    private String accountCode;
    private String notes;

    // ── Projet : libellé résolu pour l'affichage ────────────────────
    /**
     * Nom du projet résolu côté service — lecture seule.
     */
    private String projectName;

    // ── Workflow d'approbation (detail only) ────────────────────────
    private Long submittedById;
    private LocalDateTime submittedAt;
    private Long approvedById;
    private LocalDateTime approvedAt;
    private String rejectionReason;

    // ── Relations ───────────────────────────────────────────────────
    @Builder.Default
    private List<BudgetLineItemDto> lineItems = new ArrayList<>();

    @Builder.Default
    private List<BudgetAllocationDto> allocations = new ArrayList<>();

    private List<BudgetLinkedFileDto> additionalFiles;
}