package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One line of the bulk entry of the members of a group: the minimum to register a prospect. The cohort, source,
 * campaign, inquiry date, owner and intended level come from the group.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionGroupMemberLineDto {

    private String lastName;
    private String firstName;
    private String contactEmail;
    private String contactPhone;
}
