package eu.isygoit.repository;

import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.model.Survey;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SurveyRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Survey, Long> {

}