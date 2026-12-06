package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherClassDto {

    private String code;
    private String name;
    private String levelCode;
    private String sectionCode;
    private String schoolYear;
    private int studentCount;
    private List<String> subjects;
}
