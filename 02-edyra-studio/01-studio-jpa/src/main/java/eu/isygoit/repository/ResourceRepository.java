package eu.isygoit.repository;

import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.model.Resource;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ResourceRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Resource, Long> {

    /**
     * Resources of the tenant by business code (lower-cased codes), whatever their category and status.
     */
    @Query("select r from Resource r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(r.code) in :codes")
    List<Resource> findByTenantAndLowerCodes(@Param("tenant") String tenant,
                                             @Param("codes") Collection<String> codes);

    @Query("select r from Resource r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and r.roomId is not null and r.category in :categories and r.status in :statuses")
    List<Resource> findRoomEquipmentByTenant(@Param("tenant") String tenant,
                                             @Param("categories") Collection<IEnumResourceCategory.Types> categories,
                                             @Param("statuses") Collection<IEnumResourceStatus.Types> statuses);

    @Query("select r from Resource r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and r.roomId is not null and lower(r.code) in :codes " +
            "and r.category in :categories and r.status in :statuses")
    List<Resource> findRoomEquipmentByTenantAndCodes(
            @Param("tenant") String tenant,
            @Param("codes") Collection<String> codes,
            @Param("categories") Collection<IEnumResourceCategory.Types> categories,
            @Param("statuses") Collection<IEnumResourceStatus.Types> statuses);
}