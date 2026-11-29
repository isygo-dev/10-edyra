package eu.isygoit.model;

import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class RoomSchoolYearClosedDate {

    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, length = SchemaConstantSize.CODE, nullable = false)
    private String schoolYear;

    @Column(name = SchemaColumnConstantName.C_CLOSED_DATE, nullable = false)
    private LocalDate date;
}
