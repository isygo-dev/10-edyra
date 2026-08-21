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
public class TeacherDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String specialization;     // Discipline principale
    private List<String> qualifications;
    private String status;              // ACTIVE, ON_LEAVE, RESIGNED
    private LocalDateTime hireDate;

    // Pour l'affichage
    public String getFullName() {
        return firstName + " " + lastName;
    }
}