package eu.isygoit.dto.data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimetableReoptimizationRequestDto {

    @Size(max = 64)
    private String profile;

    @Min(10)
    @Max(3600)
    private Integer maxTimeSeconds;

    @Size(max = 128)
    private String clientRef = UUID.randomUUID().toString();
}
