package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ResourceDto extends ResourceMinDto {

    private String description;

    // ── Financial / lifecycle (detail only) ─────────────────────────────────
    private LocalDate acquisitionDate;
    private Integer lifetimeYears;       // durée de vie estimée en années
    private BigDecimal purchaseCost;     // coût d'achat
    private String currency;             // ISO-4217, ex: "EUR", "TND"
    private Long supplierId;

    // ── Physical identification (detail only) ───────────────────────────────
    private String serialNumber;
    private Long roomId;                 // FK vers Salles et locaux

    // ── People (detail only) ────────────────────────────────────────────────
    private Long responsibleId;          // FK vers le personnel responsable
    private Long assignedToId;           // FK vers la personne / entité utilisatrice

    // ── Free text (detail only) ─────────────────────────────────────────────
    private String notes;
}