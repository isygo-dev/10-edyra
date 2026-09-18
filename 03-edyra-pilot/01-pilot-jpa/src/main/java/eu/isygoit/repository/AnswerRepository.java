package eu.isygoit.repository;

import eu.isygoit.model.Answer;
import eu.isygoit.model.Question;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaPagingAndSortingTenantAssignableRepository<Answer, Long> {

    List<Answer> findByTenantAndQuestion(String tenant, Question question);

    @Modifying
    @Transactional
    void deleteByQuestionId(@Param("questionId") Long questionId);
}