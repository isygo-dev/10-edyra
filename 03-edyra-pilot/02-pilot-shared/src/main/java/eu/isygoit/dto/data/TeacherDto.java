package eu.isygoit.dto.data;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDto extends TeacherMinDto {

    private String specialization;
    private List<String> qualifications;
    private LocalDateTime hireDate;

    private String staff;
    private StaffDto staffRef;
}