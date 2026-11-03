package eu.isygoit.repository;

import eu.isygoit.model.AdmissionStageEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface AdmissionStageEventRepository extends JpaRepository<AdmissionStageEvent, Long> {

    List<AdmissionStageEvent> findByTenantIgnoreCaseAndProspectIdInAndChangedAtLessThanEqualOrderByChangedAtAscIdAsc(
            String tenant, Collection<Long> prospectIds, LocalDateTime endOfPeriod);

    List<AdmissionStageEvent> findByTenantIgnoreCaseAndProspectIdOrderByChangedAtAscIdAsc(
            String tenant, Long prospectId);
}
