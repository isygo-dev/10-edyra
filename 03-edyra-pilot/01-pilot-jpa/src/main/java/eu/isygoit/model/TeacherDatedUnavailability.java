package eu.isygoit.model;

import eu.isygoit.model.schema.SchemaColumnConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDatedUnavailability {

    @Column(name = SchemaColumnConstantName.C_START_DATE, nullable = false)
    private LocalDate dateFrom;

    @Column(name = SchemaColumnConstantName.C_END_DATE, nullable = false)
    private LocalDate dateUntil;

    @Column(name = SchemaColumnConstantName.C_START_TIME)
    private LocalTime startTime;

    @Column(name = SchemaColumnConstantName.C_END_TIME)
    private LocalTime endTime;
}
