package eu.isygoit.repository;

import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.model.Survey;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SurveyRepository extends JpaPagingAndSortingTenantAssignableRepository<Survey, Long> {

    Optional<Survey> findByTenantAndTitle(String tenant, String title);

    List<Survey> findByTenantAndStatus(String tenant, IEnumSurveyStatus.Types status);
}