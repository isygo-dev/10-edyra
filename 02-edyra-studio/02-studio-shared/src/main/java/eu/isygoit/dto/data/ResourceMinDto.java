package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ResourceMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;                 // ex: "ORD-001"
    private String name;                 // ex: "Vidéoprojecteur Epson EB-2250U"
    private IEnumResourceCategory.Types category;
    private String subCategory;          // ex: "Tableau interactif"
    private IEnumResourceStatus.Types status;

    // Stock at a glance
    private Integer quantity;
    private String unit;                 // ex: "unité", "boîte"

    // Allocation target (service / classe)
    private Long serviceId;
    private Long classId;
    private Long roomId;
}