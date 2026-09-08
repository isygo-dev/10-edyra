package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResourceDto {

    private Long id;
    private String code;                // ex: "ORD-001"
    private String name;                // ex: "Vidéoprojecteur Epson EB-2250U"
    private String description;
    private IEnumResourceCategory.Types category;
    private String subCategory;         // ex: "Tableau interactif", "Ordinateur portable"
    private IEnumResourceStatus.Types status;
    private LocalDate acquisitionDate;
    private Integer lifetimeYears;      // durée de vie estimée en années
    private Double purchaseCost;        // coût d'achat en €
    private String supplier;
    private String serialNumber;
    private String location;            // ex: "Bâtiment A - Salle 101" ou "Stock"
    private String responsible;         // personne ou service responsable
    private String assignedTo;          // ex: "Classe 6A", "Service informatique"
    private String notes;
}