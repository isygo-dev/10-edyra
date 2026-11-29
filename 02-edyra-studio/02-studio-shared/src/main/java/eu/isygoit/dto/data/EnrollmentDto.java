package eu.isygoit.dto.data;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentDto extends EnrollmentMinDto {

    private String notes;

    private List<PaymentDto> payments;
    private String contactPhone;
    private String contactEmail;
    private String address;
    private String emergencyContact;
    private String medicalInfo;

    private String previousSchool;
    private String previousClass;
    private Boolean isRepeating;

    @Builder.Default
    private List<AssignmentDto> assignments = new ArrayList<>();
}