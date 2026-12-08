package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A free-text reason sent with a state change that must be explained (withdraw, cancel).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherReasonDto {

    private String reason;
}
