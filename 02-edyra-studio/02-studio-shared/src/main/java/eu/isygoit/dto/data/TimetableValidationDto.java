package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableValidationDto {

    private boolean valid;

    @Builder.Default
    private List<String> checkedConstraints = new ArrayList<>();

    @Builder.Default
    private List<TimetableConflictDto> conflicts = new ArrayList<>();
}
