package eu.isygoit.repository;

import eu.isygoit.model.StudentParentLink;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentParentLinkRepository extends JpaPagingAndSortingRepository<StudentParentLink, Long> {

}