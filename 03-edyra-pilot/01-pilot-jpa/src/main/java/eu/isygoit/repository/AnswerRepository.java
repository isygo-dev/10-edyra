package eu.isygoit.repository;

import eu.isygoit.model.Answer;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnswerRepository extends JpaPagingAndSortingTenantAssignableRepository<Answer, Long> {

}