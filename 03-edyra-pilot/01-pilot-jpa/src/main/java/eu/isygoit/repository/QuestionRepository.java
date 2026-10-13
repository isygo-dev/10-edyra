package eu.isygoit.repository;

import eu.isygoit.model.Question;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionRepository extends JpaPagingAndSortingTenantAssignableRepository<Question, Long> {

}