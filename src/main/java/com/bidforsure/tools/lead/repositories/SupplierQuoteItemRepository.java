package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.enums.BidStatus;
import com.bidforsure.tools.lead.models.SupplierQuoteItem;
import com.bidforsure.tools.supplier.models.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SupplierQuoteItemRepository extends JpaRepository<SupplierQuoteItem, Long> {

    Optional<SupplierQuoteItem> findByLeadItemLeadItemIdAndSupplierSupplierId(Long leadItemId, Long supplierId);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM SupplierQuoteItem q WHERE q.leadItem.lead.leadId = :leadId")
    void deleteByLeadId(@Param("leadId") Long leadId);

    @Query("SELECT COUNT(q) FROM SupplierQuoteItem q WHERE q.leadItem.lead.leadId = :leadId")
    long countByLeadId(@Param("leadId") Long leadId);

    /**
     * Counts portal/ops quotes that count as a supplier "response" for expansion SLA.
     */
    @Query("SELECT COUNT(q) FROM SupplierQuoteItem q " +
           "WHERE q.leadItem.leadItemId = :leadItemId " +
           "AND q.bidStatus IN :statuses")
    long countByLeadItemIdAndBidStatusIn(@Param("leadItemId") Long leadItemId,
                                         @Param("statuses") java.util.Collection<BidStatus> statuses);

    default long countResponsesByLeadItemId(Long leadItemId) {
        return countByLeadItemIdAndBidStatusIn(
            leadItemId,
            java.util.EnumSet.of(BidStatus.QUOTED, BidStatus.ACCEPTED));
    }

    Page<SupplierQuoteItem> findBySupplier(Supplier supplierId, Pageable pageable);
}
