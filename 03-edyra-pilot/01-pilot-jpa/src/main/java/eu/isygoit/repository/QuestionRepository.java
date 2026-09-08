package eu.isygoit.repository;

import eu.isygoit.model.Question;
import eu.isygoit.model.Survey;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaPagingAndSortingTenantAssignableRepository<Question, Long> {

    List<Question> findByTenantAndSurveyOrderById(String tenant, Survey survey);

    @Modifying
    @Transactional
    void deleteBySurveyId(@Param("surveyId") Long surveyId);
}