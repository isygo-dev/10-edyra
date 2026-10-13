package eu.isygoit.repository;

import eu.isygoit.model.Survey;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SurveyRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Survey, Long> {

}