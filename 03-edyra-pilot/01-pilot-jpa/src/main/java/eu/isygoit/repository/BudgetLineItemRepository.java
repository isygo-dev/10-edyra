package eu.isygoit.repository;

import eu.isygoit.model.BudgetLineItem;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BudgetLineItemRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<BudgetLineItem, Long> {

}