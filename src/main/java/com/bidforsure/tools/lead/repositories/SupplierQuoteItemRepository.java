package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.enums.SupplierQuoteStatus;
import com.bidforsure.tools.lead.models.SupplierQuoteItem;
import com.bidforsure.tools.supplier.models.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SupplierQuoteItemRepository extends JpaRepository<SupplierQuoteItem, Long> {

    Optional<SupplierQuoteItem> findByLeadItemLeadItemIdAndSupplierSupplierId(Long leadItemId, Long supplierId);

    List<SupplierQuoteItem> findByLeadItemLeadItemIdOrderBySubmittedDateDesc(Long leadItemId);

    List<SupplierQuoteItem> findByLeadItemLeadItemIdAndQuoteStatus(Long leadItemId, SupplierQuoteStatus quoteStatus);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM SupplierQuoteItem q WHERE q.leadItem.lead.leadId = :leadId")
    void deleteByLeadId(@Param("leadId") Long leadId);

    @Query("SELECT COUNT(q) FROM SupplierQuoteItem q WHERE q.leadItem.lead.leadId = :leadId")
    long countByLeadId(@Param("leadId") Long leadId);

    @Query("SELECT COUNT(q) FROM SupplierQuoteItem q " +
           "WHERE q.leadItem.leadItemId = :leadItemId " +
           "AND q.quoteStatus IN :statuses")
    long countByLeadItemIdAndQuoteStatusIn(@Param("leadItemId") Long leadItemId,
                                           @Param("statuses") java.util.Collection<SupplierQuoteStatus> statuses);

    /** Submitted/accepted quotes (volume / SLA). Does not park matching. */
    default long countResponsesByLeadItemId(Long leadItemId) {
        return countByLeadItemIdAndQuoteStatusIn(
            leadItemId,
            java.util.EnumSet.of(SupplierQuoteStatus.SUBMITTED, SupplierQuoteStatus.ACCEPTED));
    }

    Page<SupplierQuoteItem> findBySupplier(Supplier supplierId, Pageable pageable);
}
