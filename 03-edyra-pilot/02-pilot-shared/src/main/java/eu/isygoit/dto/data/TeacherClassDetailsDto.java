package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherClassDetailsDto {

    private TeacherClassDto schoolClass;
    private List<StudentLookupDto> students;
    private LocalDateTime generatedAt;
}
