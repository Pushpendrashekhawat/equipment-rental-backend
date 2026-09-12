package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.exceptions.BadRequestException;
import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.enums.SupplierQuoteStatus;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.SupplierQuoteItem;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.lead.repositories.LeadRepository;
import com.bidforsure.tools.lead.repositories.SupplierQuoteItemRepository;
import com.bidforsure.tools.lead.service.LeadService;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupplierQuoteServiceImplTest {

    private final Map<Long, SupplierQuoteItem> quotes = new HashMap<>();
    private final List<Long> submittedCallbacks = new ArrayList<>();
    private final List<Long> acceptedCallbacks = new ArrayList<>();

    private SupplierQuoteServiceImpl quoteService;

    @BeforeEach
    void setUp() {
        quotes.clear();
        submittedCallbacks.clear();
        acceptedCallbacks.clear();

        SupplierQuoteItemRepository quoteRepo = stub(SupplierQuoteItemRepository.class, (method, args) -> {
            switch (method) {
                case "findById" -> {
                    Long id = (Long) args[0];
                    return Optional.ofNullable(quotes.get(id));
                }
                case "findByLeadItemLeadItemIdAndQuoteStatus" -> {
                    Long leadItemId = (Long) args[0];
                    SupplierQuoteStatus status = (SupplierQuoteStatus) args[1];
                    return quotes.values().stream()
                        .filter(q -> q.getLeadItem().getLeadItemId() == leadItemId && q.getQuoteStatus() == status)
                        .toList();
                }
                case "findByLeadItemLeadItemIdOrderBySubmittedDateDesc" -> {
                    Long leadItemId = (Long) args[0];
                    return quotes.values().stream()
                        .filter(q -> q.getLeadItem().getLeadItemId() == leadItemId)
                        .toList();
                }
                case "findByLeadItemLeadItemIdAndSupplierSupplierId" -> {
                    return Optional.empty();
                }
                case "save" -> {
                    SupplierQuoteItem q = (SupplierQuoteItem) args[0];
                    if (q.getSupplierQuoteItemId() == 0) {
                        q.setSupplierQuoteItemId(99L);
                    }
                    quotes.put(q.getSupplierQuoteItemId(), q);
                    return q;
                }
                default -> {
                    return defaultReturn(method);
                }
            }
        });

        LeadService leadService = stub(LeadService.class, (method, args) -> {
            if ("onSupplierQuoteSubmitted".equals(method)) {
                submittedCallbacks.add((Long) args[0]);
                return null;
            }
            if ("onSupplierQuoteAccepted".equals(method)) {
                acceptedCallbacks.add((Long) args[0]);
                return null;
            }
            return defaultReturn(method);
        });

        EmailService emailService = null;

        LeadItemMappingRepository mappingRepo = stub(LeadItemMappingRepository.class,
            (method, args) -> "findByLeadItemAndSupplierEquipment_Supplier".equals(method)
                ? List.of()
                : defaultReturn(method));

        LeadItem submitItem = leadItem(62L, LeadStatus.QUALIFIED);
        submitItem.setItemStatus(ItemStatus.MATCHED);

        SupplierRepository supplierRepo = stub(SupplierRepository.class, (method, args) -> {
            if ("findByUser".equals(method)) {
                Supplier supplier = new Supplier();
                supplier.setSupplierId(8L);
                supplier.setUser((User) args[0]);
                return Optional.of(supplier);
            }
            return defaultReturn(method);
        });

        LeadItemRepository leadItemRepoWithSubmit = stub(LeadItemRepository.class, (method, args) -> {
            if ("findById".equals(method)) {
                Long id = (Long) args[0];
                if (id == 62L && quotes.isEmpty()) {
                    return Optional.of(submitItem);
                }
                return quotes.values().stream()
                    .map(SupplierQuoteItem::getLeadItem)
                    .filter(item -> item.getLeadItemId() == id)
                    .findFirst();
            }
            if ("save".equals(method)) {
                return args[0];
            }
            return defaultReturn(method);
        });

        quoteService = new SupplierQuoteServiceImpl(
            quoteRepo,
            leadItemRepoWithSubmit,
            stub(LeadRepository.class, (method, args) -> "save".equals(method) ? args[0] : defaultReturn(method)),
            supplierRepo,
            stub(SupplierEquipmentRepository.class, (method, args) -> defaultReturn(method)),
            leadService,
            emailService,
            mappingRepo,
            "offleet.com"
        );
    }

    @Test
    void acceptMissingQuoteIsNotFound() {
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> quoteService.acceptQuote(9L, null));
        assertEquals("Quote not found: 9", ex.getMessage());
    }

    @Test
    void rejectMissingQuoteIsNotFound() {
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> quoteService.rejectQuote(9L, null));
        assertEquals("Quote not found: 9", ex.getMessage());
    }

    @Test
    void acceptRejectsSiblingSubmittedQuotesAndParksMatching() {
        LeadItem item = leadItem(62L, LeadStatus.QUALIFIED);
        SupplierQuoteItem winner = quote(1L, item, SupplierQuoteStatus.SUBMITTED);
        SupplierQuoteItem sibling = quote(2L, item, SupplierQuoteStatus.SUBMITTED);
        quotes.put(1L, winner);
        quotes.put(2L, sibling);

        quoteService.acceptQuote(1L, null);

        assertEquals(SupplierQuoteStatus.ACCEPTED, winner.getQuoteStatus());
        assertEquals(SupplierQuoteStatus.REJECTED, sibling.getQuoteStatus());
        assertEquals(ItemStatus.ACCEPTED, item.getItemStatus());
        assertEquals(LeadStatus.UNDER_NEGOTIATION, item.getLead().getLeadStatus());
        assertEquals(List.of(62L), acceptedCallbacks);
        assertTrue(submittedCallbacks.isEmpty());
    }

    @Test
    void acceptSecondWinnerOnSameItemIsRejected() {
        LeadItem item = leadItem(62L, LeadStatus.UNDER_NEGOTIATION);
        quotes.put(1L, quote(1L, item, SupplierQuoteStatus.ACCEPTED));
        quotes.put(2L, quote(2L, item, SupplierQuoteStatus.SUBMITTED));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> quoteService.acceptQuote(2L, null));
        assertEquals("Another quote is already accepted for this lead item", ex.getMessage());
        assertTrue(acceptedCallbacks.isEmpty());
    }

    @Test
    void rejectAcceptedQuoteIsInvalidTransition() {
        LeadItem item = leadItem(62L, LeadStatus.UNDER_NEGOTIATION);
        quotes.put(1L, quote(1L, item, SupplierQuoteStatus.ACCEPTED));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> quoteService.rejectQuote(1L, null));
        assertEquals("Cannot reject an already accepted quote", ex.getMessage());
    }

    @Test
    void submitDoesNotParkMatching() {
        User user = new User();
        SupplierQuoteRequest request = new SupplierQuoteRequest();
        request.setLeadItemId(62L);
        request.setQuantity(1);
        request.setUnitRate(1000.0);

        quoteService.submitQuote(user, request);

        assertEquals(List.of(62L), submittedCallbacks);
        assertTrue(acceptedCallbacks.isEmpty());
        assertEquals(SupplierQuoteStatus.SUBMITTED, quotes.get(99L).getQuoteStatus());
    }

    private LeadItem leadItem(long id, LeadStatus leadStatus) {
        Lead lead = new Lead();
        lead.setLeadStatus(leadStatus);
        lead.setLeadId(10L);
        Product product = new Product();
        product.setName("Excavator");
        LeadItem item = new LeadItem();
        item.setLeadItemId(id);
        item.setLead(lead);
        item.setProduct(product);
        item.setQuantity(1);
        item.setItemStatus(ItemStatus.QUOTED);
        return item;
    }

    private SupplierQuoteItem quote(long id, LeadItem item, SupplierQuoteStatus status) {
        Supplier supplier = new Supplier();
        supplier.setSupplierId(id);
        SupplierQuoteItem quote = new SupplierQuoteItem();
        quote.setSupplierQuoteItemId(id);
        quote.setLeadItem(item);
        quote.setSupplier(supplier);
        quote.setQuoteStatus(status);
        quote.setQuantity(1);
        quote.setUnitRate(100.0);
        return quote;
    }

    private interface Handler {
        Object handle(String method, Object[] args);
    }

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type, Handler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "toString" -> type.getSimpleName() + "Stub";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> null;
                };
            }
            return handler.handle(method.getName(), args == null ? new Object[0] : args);
        });
    }

    private static Object defaultReturn(String method) {
        return null;
    }
}
