package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetAllocationDto extends BudgetAllocationMinDto {

    /**
     * Libellé résolu de la cible — lecture seule, alimenté par le service à
     * partir de la table référencée par {@code allocationType}.
     */
    private String targetName;

    private LocalDate allocatedAt;
    private List<BudgetAllocationLinkedFileDto> additionalFiles;
}