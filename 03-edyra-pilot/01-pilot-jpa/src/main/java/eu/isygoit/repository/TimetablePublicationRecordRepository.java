package eu.isygoit.repository;

import eu.isygoit.model.TimetablePublicationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TimetablePublicationRecordRepository
        extends JpaRepository<TimetablePublicationRecord, Long> {

    Optional<TimetablePublicationRecord> findFirstByTenantAndSchoolYearAndSchoolClassOrderByPublishedAtDescIdDesc(
            String tenant, String schoolYear, String schoolClass);

    List<TimetablePublicationRecord> findByTenantAndSchoolYearAndSchoolClassOrderByPublishedAtDescIdDesc(
            String tenant, String schoolYear, String schoolClass);
}
