package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDto {

    private Long id;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String email;
    private String phone;
    private String status;              // ACTIVE, GRADUATED, TRANSFERRED
    private LocalDate enrollmentDate; // date d'inscription à l'établissement

    // Pour l'affichage
    public String getFullName() {
        return firstName + " " + lastName;
    }
}