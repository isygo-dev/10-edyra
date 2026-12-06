package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherGuardianContactDto {

    private String name;
    private String relationship;
    private String email;
    private String phone;
    private String alternatePhone;
    private boolean primaryContact;
    private boolean emergencyContact;
}
