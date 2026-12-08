package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * One page of a STUDIO list. {@code content} is never null.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudioPageDto<T> {

    private List<T> content;
    private long totalElements;
    private int totalPages;
    private int page;
    private int size;
}
