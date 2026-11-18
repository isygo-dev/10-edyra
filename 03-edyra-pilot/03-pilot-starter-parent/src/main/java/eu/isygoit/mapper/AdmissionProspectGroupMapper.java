package eu.isygoit.mapper;

import eu.isygoit.dto.data.AdmissionProspectGroupDto;
import eu.isygoit.enums.IEnumProspectStatus;
import eu.isygoit.model.AdmissionProspectGroup;
import eu.isygoit.repository.AdmissionProspectRepository;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Mapper for {@link AdmissionProspectGroup} and {@link AdmissionProspectGroupDto}. The read-only member counters are looked up from the
 * prospects pointing to the group.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public abstract class AdmissionProspectGroupMapper implements EntityMapper<AdmissionProspectGroup, AdmissionProspectGroupDto> {

    @Autowired
    private AdmissionProspectRepository prospects;

    @AfterMapping
    protected void fillMemberCounts(AdmissionProspectGroup entity, @MappingTarget AdmissionProspectGroupDto dto) {
        if (entity.getId() == null || entity.getTenant() == null) {
            return;
        }
        dto.setMemberCount(prospects.countByTenantIgnoreCaseAndGroupId(entity.getTenant(), entity.getId()));
        dto.setOpenMemberCount(prospects.countByTenantIgnoreCaseAndGroupIdAndStatus(
                entity.getTenant(), entity.getId(), IEnumProspectStatus.Types.OPEN));
    }
}
