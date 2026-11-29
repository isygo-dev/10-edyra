package eu.isygoit.repository;

import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumProspectStatus;
import eu.isygoit.model.AdmissionProspect;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionProspectRepository extends JpaPagingAndSortingTenantAssignableRepository<AdmissionProspect, Long> {

    Optional<AdmissionProspect> findByIdAndTenantIgnoreCase(Long id, String tenant);

    /**
     * Prospects of the cohort with this first and last name (case-insensitive).
     */
    List<AdmissionProspect> findByTenantIgnoreCaseAndCohortAndFirstNameIgnoreCaseAndLastNameIgnoreCase(
            String tenant, String cohort, String firstName, String lastName);

    /**
     * Same person already registered for the cohort (same name and e-mail, a missing e-mail matching only a missing
     * e-mail): the unique key of the table. {@code excludedId} leaves one prospect out (the one being edited).
     */
    default boolean existsDuplicate(String tenant, String cohort, String firstName, String lastName, String email,
                                    Long excludedId) {
        return findByTenantIgnoreCaseAndCohortAndFirstNameIgnoreCaseAndLastNameIgnoreCase(
                tenant, cohort, firstName, lastName).stream()
                .filter(other -> excludedId == null || !excludedId.equals(other.getId()))
                .anyMatch(other -> email == null
                        ? other.getContactEmail() == null : email.equalsIgnoreCase(other.getContactEmail()));
    }

    /**
     * Prospects of the given status with this first and last name (case-insensitive); the caller then checks the
     * date of birth or the e-mail.
     */
    List<AdmissionProspect> findByTenantIgnoreCaseAndStatusAndFirstNameIgnoreCaseAndLastNameIgnoreCase(
            String tenant, IEnumProspectStatus.Types status, String firstName, String lastName);

    List<AdmissionProspect> findByTenantIgnoreCaseAndGroupId(String tenant, Long groupId);

    long countByTenantIgnoreCaseAndGroupId(String tenant, Long groupId);

    long countByTenantIgnoreCaseAndGroupIdAndStatus(String tenant, Long groupId, IEnumProspectStatus.Types status);

    List<AdmissionProspect> findByTenantIgnoreCaseAndGroupIdAndStatus(String tenant, Long groupId,
                                                                      IEnumProspectStatus.Types status);

    long countByTenantIgnoreCaseAndStatus(String tenant, IEnumProspectStatus.Types status);

    long countByTenantIgnoreCaseAndStatusAndCurrentStage(String tenant, IEnumProspectStatus.Types status,
                                                         IEnumAdmissionStage.Types currentStage);

    /**
     * Open prospects whose follow-up date is before {@code date} (overdue follow-ups).
     */
    long countByTenantIgnoreCaseAndStatusAndNextFollowUpDateBefore(String tenant, IEnumProspectStatus.Types status,
                                                                   LocalDate date);
}
