package eu.isygoit.model;

import eu.isygoit.model.schema.SchemaColumnConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class TimeTableBreak {

    @Column(name = SchemaColumnConstantName.C_START_TIME, nullable = false)
    private LocalTime startTime;

    @Column(name = SchemaColumnConstantName.C_END_TIME, nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_BREAK_TYPE, nullable = false, length = 20)
    private Type type;

    public enum Type {
        LUNCH,
        RECESS,
        OTHER
    }
}
