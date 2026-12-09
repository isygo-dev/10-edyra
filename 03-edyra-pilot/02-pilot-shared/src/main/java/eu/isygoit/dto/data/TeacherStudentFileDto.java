package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherStudentFileDto {

    private String studentCode;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String imagePath;
    private boolean teacherAccommodationsFlag;
    private List<TeacherClassDto> classes;
    private List<TeacherGuardianContactDto> guardians;
    private LocalDateTime generatedAt;
}
