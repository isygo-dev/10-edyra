package eu.isygoit.repository;

import eu.isygoit.model.AdmissionProspect;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionProspectRepository extends JpaRepository<AdmissionProspect, Long> {

    Optional<AdmissionProspect> findByIdAndTenantIgnoreCase(Long id, String tenant);

    List<AdmissionProspect> findByTenantIgnoreCaseAndInquiryDateBetween(
            String tenant, LocalDate from, LocalDate to);

    List<AdmissionProspect> findByTenantIgnoreCaseAndCohortAndInquiryDateBetween(
            String tenant, String cohort, LocalDate from, LocalDate to);
}
