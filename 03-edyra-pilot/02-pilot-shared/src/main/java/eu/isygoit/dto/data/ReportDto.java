package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDto extends ReportMinDto {

    private String description;
    private Map<String, Object> parameters;
    private List<String> recipients;
    private LocalDateTime lastGeneratedAt;
    private String lastGeneratedBy;
}