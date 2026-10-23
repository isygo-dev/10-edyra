package eu.isygoit.repository;

import eu.isygoit.model.Question;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionRepository extends JpaPagingAndSortingRepository<Question, Long> {

}