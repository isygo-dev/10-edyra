package eu.isygoit.repository;

import eu.isygoit.model.SurveyQuestionAnswer;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnswerRepository extends JpaPagingAndSortingTenantAssignableRepository<SurveyQuestionAnswer, Long> {

}