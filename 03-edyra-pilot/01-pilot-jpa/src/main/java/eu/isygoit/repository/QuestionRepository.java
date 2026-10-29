package eu.isygoit.repository;

import eu.isygoit.model.SurveyQuestion;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionRepository extends JpaPagingAndSortingRepository<SurveyQuestion, Long> {

}