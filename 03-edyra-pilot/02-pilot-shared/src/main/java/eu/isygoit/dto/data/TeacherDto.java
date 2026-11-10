package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDto extends TeacherMinDto {

    private String specialization;
    private List<String> qualifications;

    private String mainSubject;
    private SubjectDto mainSubjectRef;
    private List<SubjectDto> secondarySubjects;
    private List<SchoolLevelDto> teachingLevels;

    private String staff;
}