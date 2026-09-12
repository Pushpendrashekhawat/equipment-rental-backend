package com.bidforsure.tools.lead.mapper;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.lead.constant.LeadConstants;
import com.bidforsure.tools.lead.dtos.*;
import com.bidforsure.tools.lead.enums.PaymentStatus;
import com.bidforsure.tools.lead.enums.PaymentType;
import com.bidforsure.tools.lead.enums.TenureUnit;
import com.bidforsure.tools.lead.models.*;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.settings.dtos.AddressRequest;
import com.bidforsure.tools.settings.dtos.AddressResponse;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.bidforsure.tools.supplier.enums.ImageType;
import com.bidforsure.tools.supplier.enums.RentalUnit;
import com.bidforsure.tools.supplier.enums.ShiftType;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.DateTimeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class LeadDataMapper {
    private LeadDataMapper() {

    }

    public static LeadListingResponseDTO mapLeadItemToResponseDTO(Supplier supplier, LeadItem leadItem, LeadItemMapping leadItemMapping) {
        Lead lead = leadItem.getLead();
        Product product = leadItem.getProduct();
        Address jobsiteAddress = lead != null ? lead.getJobsiteAddress() : null;
        MasterEquipment masterEquipment = leadItem.getMasterEquipment();
        List<SupplierQuoteItem> supplierQuoteItems = null;
        if (supplier != null) {
            supplierQuoteItems = Optional.ofNullable(leadItem.getSupplierQuoteItems())
                .orElse(Collections.emptyList())
                .stream()
                .filter(item -> item.getSupplier().getSupplierId() == supplier.getSupplierId())
                .toList();

        }
        return LeadListingResponseDTO.builder()
            .leadItemId(leadItem.getLeadItemId())
            .productName(product != null ? product.getName() : null)
            .jobStartDate(DateTimeUtils.formatDate(leadItem.getRentalStartDate(), DateTimeUtils.DATE_FORMAT_1))
            .jobEndDate(DateTimeUtils.formatDate(leadItem.getRentalEndDate(), DateTimeUtils.DATE_FORMAT_1))
            .minCapacity(effectiveMinCapacity(leadItem))
            .maxCapacity(effectiveMaxCapacity(leadItem))
            .capacityUnit(effectiveCapacityUnit(leadItem))
            .city(jobsiteAddress != null ? jobsiteAddress.getCity() : null)
            .state(jobsiteAddress != null ? jobsiteAddress.getState() : null)
            .brand(masterEquipment != null ? masterEquipment.getBrand() : null)
            .model(masterEquipment != null ? masterEquipment.getModel() : null)
            .tenureUnit(leadItem.getTenureUnit())
            .tenureValue(leadItem.getTenureValue())
            .supplierQuoteResponse(supplierQuoteItems != null && !supplierQuoteItems.isEmpty()
                ? supplierQuoteItems.stream().map(LeadDataMapper::mapToSupplierQuoteResponse).collect(Collectors.toList())
                : null)
            .createdAgo(LeadDataMapper.buildCreatedAgo(leadItem.getCreatedDate()))
            .viewed(leadItemMapping != null ? leadItemMapping.getIsRead() : null)
            .build();
    }

    /** Prefer exact demand; else Product band. */
    static Double effectiveMinCapacity(LeadItem leadItem) {
        if (leadItem == null) {
            return null;
        }
        if (leadItem.getExactCapacity() != null) {
            return leadItem.getExactCapacity();
        }
        Product product = leadItem.getProduct();
        return product != null ? product.getMinCapacity() : null;
    }

    static Double effectiveMaxCapacity(LeadItem leadItem) {
        if (leadItem == null) {
            return null;
        }
        if (leadItem.getExactCapacity() != null) {
            return leadItem.getExactCapacity();
        }
        Product product = leadItem.getProduct();
        return product != null ? product.getMaxCapacity() : null;
    }

    static CapacityUnit effectiveCapacityUnit(LeadItem leadItem) {
        if (leadItem == null) {
            return null;
        }
        if (leadItem.getExactCapacityUnit() != null) {
            return leadItem.getExactCapacityUnit();
        }
        Product product = leadItem.getProduct();
        return product != null ? product.getCapacityUnit() : null;
    }

    public static String buildCreatedAgo(LocalDateTime createdDate) {
        if (createdDate == null) {
            return null;
        }
        Duration duration = Duration.between(createdDate, LocalDateTime.now());
        long days = duration.toDays();
        if (days > 0) {
            return days == 1 ? LeadConstants.DAY_AGO_1 : days + LeadConstants.SPACE + LeadConstants.DAYS_AGO;
        }
        long hours = duration.toHours();
        if (hours > 0) {
            return hours == 1 ? LeadConstants.HOUR_AGO_1 : hours + LeadConstants.SPACE + LeadConstants.HOURS_AGO;
        }
        long minutes = duration.toMinutes();
        if (minutes > 0) {
            return minutes == 1 ? LeadConstants.MINUTE_AGO_1 : minutes + LeadConstants.SPACE + LeadConstants.MINUTES_AGO;
        }
        return LeadConstants.JUST_NOW;
    }

    public static LeadItemDetailsResponseDTO mapLeadItemDetailsToResponseDTO(LeadItem leadItem) {
        Lead lead = leadItem.getLead();
        Product product = leadItem.getProduct();
        List<String> subcategories = Optional.ofNullable(product).map(Product::getSubcategories).orElse(Collections.emptyList()).stream().map(Subcategory::getName).toList();
        List<String> categories = Optional.ofNullable(product).map(Product::getCategories).orElse(Collections.emptyList()).stream().map(Category::getName).toList();
        Address jobsiteAddress = lead != null ? lead.getJobsiteAddress() : null;
        MasterEquipment masterEquipment = leadItem.getMasterEquipment();
        return LeadItemDetailsResponseDTO.builder()
            .leadItemId(leadItem.getLeadItemId())
            .quantity(leadItem.getQuantity())
            .rentalDays(leadItem.getRentalDays())
            .estimatedUnitRate(leadItem.getEstimatedUnitRate())
            .estimatedTotalRate(leadItem.getEstimatedTotalRate())
            .rentalUnit(leadItem.getRentalUnit() != null ? leadItem.getRentalUnit().toString() : null)
            .rentalUnitRate(leadItem.getRentalUnitRate())
            .preferredBrand(leadItem.getPreferredBrand())
            .preferredModel(leadItem.getPreferredModel())
            .preferredYear(leadItem.getPreferredYear())
            .exactCapacity(leadItem.getExactCapacity())
            .exactCapacityUnit(leadItem.getExactCapacityUnit())
            .itemStatus(leadItem.getItemStatus())
            .createdAgo(buildCreatedAgo(leadItem.getCreatedDate()))
            .jobStartDate(DateTimeUtils.formatDate(leadItem.getRentalStartDate(), DateTimeUtils.DATE_FORMAT_1))
            .jobEndDate(DateTimeUtils.formatDate(leadItem.getRentalEndDate(), DateTimeUtils.DATE_FORMAT_1))
            .shiftType(lead != null && lead.getShiftType() != null? lead.getShiftType().toString() : null)
            .shiftHrs(lead != null ? lead.getShiftHrs() : null)
            .foodIncluded(lead != null ? lead.isFoodIncluded() : null)
            .accommodationIncluded(lead != null ? lead.isAccommodationIncluded() : null)
            .operatorIncluded(lead != null ? lead.isOperatorIncluded() : null)
            .fuelIncluded(lead != null ? lead.isFuelIncluded() : null)
            .advanceRentMonths(lead != null ? lead.getAdvanceRentMonths() : null)
            .isAdvanceIncluded(lead != null ? lead.getIsAdvanceIncluded() : null)
            .paymentTermDays(lead != null ? lead.getPaymentTermDays() : null)
            .leadId(lead != null ? lead.getLeadId() : null)
            .leadNumber(lead != null ? lead.getLeadNumber() : null)
            .city(jobsiteAddress != null ? jobsiteAddress.getCity() : null)
            .state(jobsiteAddress != null ? jobsiteAddress.getState() : null)
            .addressLine1(jobsiteAddress != null ? jobsiteAddress.getAddressLine() : null)
            .pincode(jobsiteAddress != null ? jobsiteAddress.getPincode() : null)
            .productId(product != null ? product.getId() : null)
            .productName(product != null ? product.getName() : null)
            .productDescription(product != null ? product.getDescription() : null)
            .subCategories(subcategories)
            .categories(categories)
            .minCapacity(effectiveMinCapacity(leadItem))
            .maxCapacity(effectiveMaxCapacity(leadItem))
            .capacityUnit(effectiveCapacityUnit(leadItem))
            .brand(masterEquipment != null ? masterEquipment.getBrand() : null)
            .model(masterEquipment != null ? masterEquipment.getModel() : null)
            .tenureValue(leadItem.getTenureValue())
            .tenureUnit(leadItem.getTenureUnit())
            .build();
    }

    public static LeadItemDetailsResponseDTO mapLeadItemDetailsToMyLeadDetailsResponseDTO(Supplier supplier, LeadItem leadItem, LeadItemMapping leadItemMapping) {
        LeadItemDetailsResponseDTO leadItemDetailsResponseDTO = mapLeadItemDetailsToResponseDTO(leadItem);
        Lead lead = leadItem.getLead();
        List<SupplierQuoteItem> supplierQuoteItems = Optional.ofNullable(leadItem.getSupplierQuoteItems())
                .orElse(Collections.emptyList())
                .stream()
                .filter(item -> item.getSupplier().getSupplierId() == supplier.getSupplierId())
                .toList();
        leadItemDetailsResponseDTO.setContractType(lead != null ? lead.getContractType() : null);
        leadItemDetailsResponseDTO.setProjectName(lead != null ? lead.getProjectName() : null);
        leadItemDetailsResponseDTO.setProjectType(lead != null ? lead.getProjectType() : null);
        leadItemDetailsResponseDTO.setSupplierEquipmentId(leadItemMapping != null && leadItemMapping.getSupplierEquipment() != null ? leadItemMapping.getSupplierEquipment().getEquipmentId() : null);
        leadItemDetailsResponseDTO.setIsSupplierEquipmentImageAvailable(leadItemMapping != null && leadItemMapping.getSupplierEquipment() != null && !CollectionUtils.isEmpty(leadItemMapping.getSupplierEquipment().getImages()) && leadItemMapping.getSupplierEquipment().getImages().stream().anyMatch(image -> ImageType.PRODUCT.equals(image.getImageType())));
        if (!supplierQuoteItems.isEmpty()) {
            leadItemDetailsResponseDTO.setSupplierQuoteResponse(supplierQuoteItems.stream().map(LeadDataMapper::mapToSupplierQuoteResponse).collect(Collectors.toList()));
        }
        return leadItemDetailsResponseDTO;
    }

    public static SupplierQuoteResponse mapToSupplierQuoteResponse(SupplierQuoteItem quote) {
        return SupplierQuoteResponse.builder()
            .supplierQuoteItemId(quote.getSupplierQuoteItemId())
            .leadItemId(quote.getLeadItem() != null ? quote.getLeadItem().getLeadItemId() : null)
            .supplierId(quote.getSupplier() != null ? quote.getSupplier().getSupplierId() : null)
            .quantity(quote.getQuantity())
            .unitRate(quote.getUnitRate())
            .build();
    }

    public static Lead mapCreateLeadRequestToLead(User user, CreateLeadRequest request, Address jobsiteAddress, Address billingAddress) {
        return mapCreateLeadRequestToLead(user, request, jobsiteAddress, billingAddress, null);
    }

    public static Lead mapCreateLeadRequestToLead(
        User user,
        CreateLeadRequest request,
        Address jobsiteAddress,
        Address billingAddress,
        String leadNumber
    ) {
        Lead lead = new Lead();
        lead.setUser(user);
        lead.setLeadNumber(leadNumber);
        applyLeadFields(lead, request, true);
        lead.setJobsiteAddress(jobsiteAddress);
        lead.setBillingAddress(billingAddress);
        return lead;
    }

    public static void applyLeadFields(Lead lead, CreateLeadRequest request) {
        applyLeadFields(lead, request, true);
    }

    /**
     * @param overwriteUnsetFinancials when true (create), financial/booking fields are written even if null.
     *                                 when false (admin update), null financial request fields are left unchanged.
     */
    public static void applyLeadFields(Lead lead, CreateLeadRequest request, boolean overwriteUnsetFinancials) {
        lead.setGstNumber(request.getGst());
        lead.setProjectName(request.getProjectName());
        lead.setProjectType(request.getProjectType());
        lead.setShiftType(StringUtils.isBlank(request.getShiftType()) ? null : ShiftType.valueOf(request.getShiftType()));
        lead.setShiftHrs(request.getShiftHrs());
        lead.setContractType(request.getContractType());
        lead.setFoodIncluded(request.isFoodIncluded());
        lead.setAccommodationIncluded(request.isAccommodationIncluded());
        lead.setOperatorIncluded(request.isOperatorIncluded());
        lead.setFuelIncluded(request.isFuelIncluded());
        lead.setAdvanceRentMonths(request.getAdvanceRentMonths());
        lead.setIsAdvanceIncluded(request.getIsAdvanceIncluded());
        lead.setPaymentTermDays(request.getPaymentTermDays());
        lead.setLeadTitle(request.getLeadTitle());
        lead.setLeadDescription(trimToNull(request.getLeadDescription()));
        lead.setRemarks(trimToNull(request.getRemarks()));
        lead.setLeadSource(request.getLeadSource());

        if (overwriteUnsetFinancials) {
            lead.setEstimatedRentalAmount(request.getRentalCharge());
            lead.setEstimatedTotalGst(request.getTotalGst());
            lead.setEstimatedSubTotal(request.getSubTotal());
            lead.setEstimatedTotalAmount(request.getTotalAmountPay());
            lead.setBookingAmount(request.getPartialAmount());
            lead.setIsBookingAmountPaid(request.isPartial());
            return;
        }

        if (request.getRentalCharge() != null) {
            lead.setEstimatedRentalAmount(request.getRentalCharge());
        }
        if (request.getTotalGst() != null) {
            lead.setEstimatedTotalGst(request.getTotalGst());
        }
        if (request.getSubTotal() != null) {
            lead.setEstimatedSubTotal(request.getSubTotal());
        }
        if (request.getTotalAmountPay() != null) {
            lead.setEstimatedTotalAmount(request.getTotalAmountPay());
        }
        if (request.getPartialAmount() != null) {
            lead.setBookingAmount(request.getPartialAmount());
            lead.setIsBookingAmountPaid(request.isPartial());
        }
    }

    public static void applyAddressFields(Address address, AddressRequest request) {
        if (address == null || request == null) {
            return;
        }
        address.setAddressLine(request.getAddressLine());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setDistrict(request.getDistrict());
        address.setPincode(request.getPincode());
    }

    public static Address mapAddressRequestToAddress(AddressRequest request, AddressType addressType) {
        Address address = new Address();
        applyAddressFields(address, request);
        address.setAddressType(addressType);
        return address;
    }

    public static LeadItem mapToLeadItem(Lead lead, CreateLeadItemRequest request, Product product, MasterEquipment masterEquipment, CreateLeadRequest createLeadRequest) {
        LeadItem item = new LeadItem();
        item.setLead(lead);
        applyLeadItemFields(item, request, product, masterEquipment, createLeadRequest);
        return item;
    }

    public static void applyLeadItemFields(
        LeadItem item,
        CreateLeadItemRequest request,
        Product product,
        MasterEquipment masterEquipment,
        CreateLeadRequest createLeadRequest
    ) {
        item.setProduct(product);
        item.setMasterEquipment(masterEquipment);
        item.setQuantity(request.getQuantity());
        item.setPreferredBrand(trimToNull(request.getPreferredBrand()));
        item.setPreferredModel(trimToNull(request.getPreferredModel()));
        item.setPreferredYear(trimToNull(request.getPreferredYear()));
        item.setExactCapacity(request.getExactCapacity());
        item.setExactCapacityUnit(parseCapacityUnit(request.getExactCapacityUnit()));
        if (item.getExactCapacity() != null && item.getExactCapacityUnit() == null && product != null) {
            item.setExactCapacityUnit(product.getCapacityUnit());
        }

        LocalDate rentalStartDate = parseLocalDate(request.getRentalStartDate());
        LocalDate rentalEndDate = parseLocalDate(request.getRentalEndDate());
        Integer tenureValue = request.getTenureValue();
        TenureUnit tenureUnit = parseTenureUnit(request.getTenureUnit());
        if (tenureValue != null && tenureUnit == null) {
            tenureUnit = TenureUnit.MONTHS;
        }
        item.setTenureValue(tenureValue);
        item.setTenureUnit(tenureUnit);

        if (rentalStartDate != null && rentalEndDate == null && tenureValue != null && tenureUnit != null) {
            rentalEndDate = deriveEndDateFromTenure(rentalStartDate, tenureValue, tenureUnit);
        }

        item.setRentalStartDate(rentalStartDate);
        item.setRentalEndDate(rentalEndDate);
        item.setRentalDays(computeRentalDays(rentalStartDate, rentalEndDate, tenureValue, tenureUnit));
        item.setRentalUnit(StringUtils.isNotBlank(createLeadRequest.getRentalUnit())
            ? RentalUnit.valueOf(createLeadRequest.getRentalUnit()) : null);
        item.setRentalUnitRate(createLeadRequest.getRentalCharge());
        if (request.getEstimatedUnitRate() != null && request.getEstimatedTotalRate() != null) {
            item.setEstimatedUnitRate(request.getEstimatedUnitRate());
            item.setEstimatedTotalRate(request.getEstimatedTotalRate());
        } else if (item.getQuantity() != null && item.getRentalUnitRate() != null && item.getRentalDays() != null) {
            double rentalAmount = item.getRentalUnitRate() * item.getQuantity();
            if (RentalUnit.MONTH.toString().equalsIgnoreCase(createLeadRequest.getRentalUnit())) {
                rentalAmount = rentalAmount / 30;
            } else if (RentalUnit.WEEK.toString().equalsIgnoreCase(createLeadRequest.getRentalUnit())) {
                rentalAmount = rentalAmount / 7;
            } else if (RentalUnit.HOUR.toString().equalsIgnoreCase(createLeadRequest.getRentalUnit())) {
                rentalAmount = rentalAmount * 8;
            }
            item.setEstimatedUnitRate(rentalAmount * item.getRentalDays() / item.getQuantity());
            item.setEstimatedTotalRate(rentalAmount * item.getRentalDays());
        }
    }

    private static String trimToNull(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return value.trim();
    }

    private static CapacityUnit parseCapacityUnit(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            return CapacityUnit.valueOf(trimmed.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public static LeadPayment mapToLeadPaymentInitialValues(Lead savedLead, CreateLeadRequest request) {
        LeadPayment leadPayment = new LeadPayment();
        leadPayment.setLead(savedLead);
        double amount = request.isPartial() ? request.getPartialAmount() : request.getTotalAmountPay();
        leadPayment.setPaymentType(request.isPartial() ? PaymentType.BOOKING : PaymentType.RENTAL);
        leadPayment.setAmount(amount);
        leadPayment.setPaymentStatus(PaymentStatus.PENDING);
        return leadPayment;
    }

    public static void mapToUser(User user, CreateLeadRequest request) {
        user.setEmail(request.getEmail());
        user.setGst(request.getGst());
        user.setFullName(request.getFirstName() + (StringUtils.isNotBlank(request.getLastName()) ? " " + request.getLastName() : StringUtils.EMPTY));
        if (StringUtils.isNotBlank(request.getCompanyName())) {
            user.setBusinessName(request.getCompanyName().trim());
        }
    }

    private static LocalDate parseLocalDate(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        return LocalDate.parse(trimmed);
    }

    private static TenureUnit parseTenureUnit(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            return TenureUnit.valueOf(trimmed.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static LocalDate deriveEndDateFromTenure(LocalDate startDate, int tenureValue, TenureUnit tenureUnit) {
        return switch (tenureUnit) {
            case DAYS -> startDate.plusDays(tenureValue);
            case MONTHS -> startDate.plusMonths(tenureValue);
            case YEARS -> startDate.plusYears(tenureValue);
        };
    }

    private static Integer computeRentalDays(
        LocalDate rentalStartDate,
        LocalDate rentalEndDate,
        Integer tenureValue,
        TenureUnit tenureUnit
    ) {
        if (rentalStartDate != null && rentalEndDate != null) {
            return (int) ChronoUnit.DAYS.between(rentalStartDate, rentalEndDate) + 1;
        }
        if (tenureValue != null && tenureUnit != null) {
            return switch (tenureUnit) {
                case DAYS -> tenureValue;
                case MONTHS -> tenureValue * 30;
                case YEARS -> tenureValue * 365;
            };
        }
        return null;
    }

    public static AdminLeadDetailsResponse mapAdminLeadToResponseDTO(Lead lead) {
        return mapAdminLeadToResponseDTO(lead, false);
    }

    /**
     * @param includeMappings when true, hydrate supplier mappings on each item (detail view).
     */
    public static AdminLeadDetailsResponse mapAdminLeadToResponseDTO(Lead lead, boolean includeMappings) {
        User user = lead.getUser();
        String fullName = user != null ? user.getFullName() : null;
        String firstName = null;
        String lastName = null;
        if (StringUtils.isNotBlank(fullName)) {
            String[] parts = fullName.trim().split("\\s+", 2);
            firstName = parts[0];
            lastName = parts.length > 1 ? parts[1] : null;
        }

        Address billingAddress = lead.getBillingAddress();
        Address jobsiteAddress = lead.getJobsiteAddress();
        AddressResponse billingAddressResponse = billingAddress != null ? AddressResponse.builder()
            .addressLine(billingAddress.getAddressLine())
            .city(billingAddress.getCity())
            .state(billingAddress.getState())
            .district(billingAddress.getDistrict())
            .pincode(billingAddress.getPincode())
            .build() : null;
        AddressResponse jobsiteAddressResponse = jobsiteAddress != null ? AddressResponse.builder()
            .addressLine(jobsiteAddress.getAddressLine())
            .city(jobsiteAddress.getCity())
            .state(jobsiteAddress.getState())
            .district(jobsiteAddress.getDistrict())
            .pincode(jobsiteAddress.getPincode())
            .build() : null;

        List<AdminLeadItemSummary> items = CollectionUtils.isEmpty(lead.getItems())
            ? Collections.emptyList()
            : lead.getItems().stream()
                .filter(item -> !Boolean.TRUE.equals(item.getIsDeleted()))
                .map(item -> mapAdminLeadItem(item, includeMappings))
                .collect(Collectors.toList());

        LeadItem leadItem = items.isEmpty()
            ? null
            : lead.getItems().stream()
                .filter(item -> !Boolean.TRUE.equals(item.getIsDeleted()))
                .findFirst()
                .orElse(null);

        return AdminLeadDetailsResponse.builder()
            .leadId(lead.getLeadId())
            .leadNumber(lead.getLeadNumber())
            .leadStatus(lead.getLeadStatus() != null ? lead.getLeadStatus().name() : null)
            .adminCreated(lead.isAdminCreated())
            .createdDate(lead.getCreatedDate() != null
                ? lead.getCreatedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                : null)
            .firstName(firstName)
            .lastName(lastName)
            .fullName(fullName)
            .companyName(user != null ? user.getBusinessName() : null)
            .email(user != null ? user.getEmail() : null)
            .mobile(user != null ? user.getPhoneNumber() : null)
            .projectName(lead.getProjectName())
            .projectType(lead.getProjectType())
            .shiftType(lead.getShiftType() != null ? lead.getShiftType().toString() : null)
            .shiftHrs(lead.getShiftHrs())
            .contractType(lead.getContractType())
            .paymentTermDays(lead.getPaymentTermDays())
            .isAdvanceIncluded(lead.getIsAdvanceIncluded())
            .advanceRentMonths(lead.getAdvanceRentMonths())
            .foodIncluded(lead.isFoodIncluded())
            .accommodationIncluded(lead.isAccommodationIncluded())
            .operatorIncluded(lead.isOperatorIncluded())
            .fuelIncluded(lead.isFuelIncluded())
            .sameBillAddress(lead.getBillingAddress() != null && lead.getJobsiteAddress() != null && lead.getBillingAddress().equals(lead.getJobsiteAddress()))
            .gstPan(lead.getGstNumber())
            .billingAddress(billingAddressResponse)
            .jobsiteAddress(jobsiteAddressResponse)
            .productName(leadItem != null && leadItem.getProduct() != null ? leadItem.getProduct().getName() : null)
            .quantity(leadItem != null ? leadItem.getQuantity() : null)
            .jobStartDate(leadItem != null ? DateTimeUtils.formatDate(leadItem.getRentalStartDate(), DateTimeUtils.DATE_FORMAT_2) : null)
            .jobEndDate(leadItem != null ? DateTimeUtils.formatDate(leadItem.getRentalEndDate(), DateTimeUtils.DATE_FORMAT_2) : null)
            .leadTitle(lead.getLeadTitle())
            .leadDescription(lead.getLeadDescription())
            .remarks(lead.getRemarks())
            .leadSource(lead.getLeadSource())
            .rentalCharge(leadItem != null ? leadItem.getRentalUnitRate() : null)
            .rentalUnit(leadItem != null && leadItem.getRentalUnit() != null ? leadItem.getRentalUnit().toString() : null)
            .items(items)
            .build();
    }

    private static AdminLeadItemSummary mapAdminLeadItem(LeadItem item, boolean includeMappings) {
        int mappingCount = item.getEquipmentMappings() == null ? 0 : item.getEquipmentMappings().size();
        List<AdminLeadMappingSummary> mappings = null;
        List<SupplierQuoteResponse> quotes = null;
        if (includeMappings && item.getEquipmentMappings() != null) {
            mappings = item.getEquipmentMappings().stream()
                .map(LeadDataMapper::mapAdminLeadMapping)
                .collect(Collectors.toList());
        }
        if (includeMappings && item.getSupplierQuoteItems() != null) {
            quotes = item.getSupplierQuoteItems().stream()
                .sorted((a, b) -> {
                    java.time.LocalDateTime aDate = a.getSubmittedDate() != null ? a.getSubmittedDate() : a.getCreatedDate();
                    java.time.LocalDateTime bDate = b.getSubmittedDate() != null ? b.getSubmittedDate() : b.getCreatedDate();
                    if (aDate == null && bDate == null) return 0;
                    if (aDate == null) return 1;
                    if (bDate == null) return -1;
                    return bDate.compareTo(aDate);
                })
                .map(LeadDataMapper::mapToAdminSupplierQuoteResponse)
                .collect(Collectors.toList());
        }
        Product product = item.getProduct();
        Category category = product != null && !CollectionUtils.isEmpty(product.getCategories())
            ? product.getCategories().get(0) : null;
        Subcategory subcategory = product != null && !CollectionUtils.isEmpty(product.getSubcategories())
            ? product.getSubcategories().get(0) : null;
        return AdminLeadItemSummary.builder()
            .leadItemId(item.getLeadItemId())
            .productId(product != null ? product.getId() : null)
            .productName(product != null ? product.getName() : null)
            .categoryId(category != null ? category.getId() : null)
            .categoryName(category != null ? category.getName() : null)
            .subcategoryId(subcategory != null ? subcategory.getId() : null)
            .subcategoryName(subcategory != null ? subcategory.getName() : null)
            .minCapacity(product != null ? product.getMinCapacity() : null)
            .maxCapacity(product != null ? product.getMaxCapacity() : null)
            .capacityUnit(product != null && product.getCapacityUnit() != null
                ? product.getCapacityUnit().name() : null)
            .exactCapacity(item.getExactCapacity())
            .exactCapacityUnit(item.getExactCapacityUnit() != null ? item.getExactCapacityUnit().name() : null)
            .quantity(item.getQuantity())
            .tenureValue(item.getTenureValue())
            .tenureUnit(item.getTenureUnit() != null ? item.getTenureUnit().name() : null)
            .itemStatus(item.getItemStatus() != null ? item.getItemStatus().name() : null)
            .matchRound(Optional.ofNullable(item.getMatchRound()).orElse(0))
            .currentGeoRing(item.getCurrentGeoRing() != null ? item.getCurrentGeoRing().name() : null)
            .brandPreferenceRelaxed(Boolean.TRUE.equals(item.getBrandPreferenceRelaxed()))
            .matchingStopped(Boolean.TRUE.equals(item.getMatchingStopped()))
            .matchingStopReason(item.getMatchingStopReason() != null ? item.getMatchingStopReason().name() : null)
            .jobStartDate(DateTimeUtils.formatDate(item.getRentalStartDate(), DateTimeUtils.DATE_FORMAT_2))
            .jobEndDate(DateTimeUtils.formatDate(item.getRentalEndDate(), DateTimeUtils.DATE_FORMAT_2))
            .rentalCharge(item.getRentalUnitRate())
            .rentalUnit(item.getRentalUnit() != null ? item.getRentalUnit().toString() : null)
            .preferredBrand(item.getPreferredBrand())
            .preferredModel(item.getPreferredModel())
            .preferredYear(item.getPreferredYear())
            .mappingCount(mappingCount)
            .mappings(mappings)
            .quotes(quotes)
            .build();
    }

    /** Admin detail quote summary (no nested lead-item recursion). */
    public static SupplierQuoteResponse mapToAdminSupplierQuoteResponse(SupplierQuoteItem quote) {
        Supplier supplier = quote.getSupplier();
        User supplierUser = supplier != null ? supplier.getUser() : null;
        Lead lead = quote.getLeadItem() != null ? quote.getLeadItem().getLead() : null;
        Long equipmentId = null;
        if (quote.getLeadItem() != null && quote.getLeadItem().getEquipmentMappings() != null && supplier != null) {
            equipmentId = quote.getLeadItem().getEquipmentMappings().stream()
                .filter(m -> m.getSupplierEquipment() != null
                    && m.getSupplierEquipment().getSupplier() != null
                    && m.getSupplierEquipment().getSupplier().getSupplierId() == supplier.getSupplierId())
                .map(m -> m.getSupplierEquipment().getEquipmentId())
                .findFirst()
                .orElse(null);
        }
        return SupplierQuoteResponse.builder()
            .supplierQuoteItemId(quote.getSupplierQuoteItemId())
            .leadId(lead != null ? lead.getLeadId() : null)
            .leadNumber(lead != null ? lead.getLeadNumber() : null)
            .leadItemId(quote.getLeadItem() != null ? quote.getLeadItem().getLeadItemId() : null)
            .supplierId(supplier != null ? supplier.getSupplierId() : null)
            .supplierBusinessName(supplier != null ? supplier.getBusinessName() : null)
            .supplierContactName(supplierUser != null ? supplierUser.getFullName() : null)
            .supplierPhone(supplierUser != null ? supplierUser.getPhoneNumber() : null)
            .quantity(quote.getQuantity())
            .unitRate(quote.getUnitRate())
            .lineSubtotal(quote.getLineSubtotal())
            .gstAmount(quote.getGstAmount())
            .lineTotal(quote.getLineTotal())
            .discountOffered(quote.getDiscountOffered())
            .discountPercentage(quote.getDiscountPercentage())
            .deliveryDays(quote.getDeliveryDays())
            .paymentTerms(quote.getPaymentTerms())
            .advancePercentage(quote.getAdvancePercentage())
            .advanceAmount(quote.getAdvanceAmount())
            .insuranceIncluded(quote.getInsuranceIncluded())
            .maintenanceIncluded(quote.getMaintenanceIncluded())
            .driverIncluded(quote.getDriverIncluded())
            .additionalNotes(quote.getAdditionalNotes())
            .quoteStatus(quote.getQuoteStatus())
            .acceptedDate(quote.getAcceptedDate() != null
                ? DateTimeUtils.formatDate(quote.getAcceptedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .expiryDate(quote.getExpiryDate() != null
                ? DateTimeUtils.formatDate(quote.getExpiryDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .submittedDate(quote.getSubmittedDate() != null
                ? DateTimeUtils.formatDate(quote.getSubmittedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .createdDate(quote.getCreatedDate() != null
                ? DateTimeUtils.formatDate(quote.getCreatedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .supplierEquipmentId(equipmentId)
            .build();
    }

    private static AdminLeadMappingSummary mapAdminLeadMapping(com.bidforsure.tools.lead.models.LeadItemMapping mapping) {
        com.bidforsure.tools.supplier.models.SupplierEquipment equipment = mapping.getSupplierEquipment();
        com.bidforsure.tools.supplier.models.Supplier supplier = equipment != null ? equipment.getSupplier() : null;
        return AdminLeadMappingSummary.builder()
            .mappingId(mapping.getMappingId())
            .supplierEquipmentId(equipment != null ? equipment.getEquipmentId() : null)
            .supplierId(supplier != null ? supplier.getSupplierId() : null)
            .supplierBusinessName(supplier != null ? supplier.getBusinessName() : null)
            .matchScore(mapping.getMatchScore())
            .matchRound(mapping.getMatchRound())
            .geoRing(mapping.getGeoRing() != null ? mapping.getGeoRing().name() : null)
            .isMatched(mapping.getIsMatched())
            .matchedDate(mapping.getMatchedDate() != null
                ? mapping.getMatchedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                : null)
            .opsAssigned(mapping.getMatchRound() == null)
            .build();
    }
}
