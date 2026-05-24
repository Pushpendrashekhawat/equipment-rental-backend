package com.bidforsure.tools.lead.mapper;

import com.bidforsure.tools.lead.constant.LeadConstants;
import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.utils.DateTimeUtils;

import java.time.Duration;
import java.time.LocalDateTime;

public class LeadDataMapper {
    private LeadDataMapper() {

    }

    public static LeadListingResponseDTO mapLeadItemToResponseDTO(LeadItem leadItem) {
        Lead lead = leadItem.getLead();
        Product product = leadItem.getProduct();
        Address jobsiteAddress = lead != null ? lead.getJobsiteAddress() : null;
        MasterEquipment masterEquipment = leadItem.getMasterEquipment();
        return LeadListingResponseDTO.builder()
            .leadItemId(leadItem.getLeadItemId())
            .productName(product != null ? product.getName() : null)
            .jobStartDate(DateTimeUtils.formatDate(leadItem.getRentalStartDate(), DateTimeUtils.DATE_FORMAT_1))
            .jobEndDate(DateTimeUtils.formatDate(leadItem.getRentalEndDate(), DateTimeUtils.DATE_FORMAT_1))
            .minCapacity(product != null ? product.getMinCapacity() : null)
            .maxCapacity(product != null ? product.getMaxCapacity() : null)
            .capacityUnit(product != null ? product.getCapacityUnit() : null)
            .city(jobsiteAddress != null ? jobsiteAddress.getCity() : null)
            .state(jobsiteAddress != null ? jobsiteAddress.getState() : null)
            .brand(masterEquipment != null ? masterEquipment.getBrand() : null)
            .model(masterEquipment != null ? masterEquipment.getModel() : null)
            .createdAgo(LeadDataMapper.buildCreatedAgo(leadItem.getCreatedDate())).build();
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
        Address jobsiteAddress = lead != null ? lead.getJobsiteAddress() : null;
        MasterEquipment masterEquipment = leadItem.getMasterEquipment();
        return LeadItemDetailsResponseDTO.builder()
            .leadItemId(leadItem.getLeadItemId())
            .equipmentType(leadItem.getEquipmentType())
            .preferredBrand(leadItem.getPreferredBrand())
            .quantity(leadItem.getQuantity())
            .rentalDays(leadItem.getRentalDays())
            .estimatedUnitRate(leadItem.getEstimatedUnitRate())
            .estimatedTotalRate(leadItem.getEstimatedTotalRate())
            .equipmentDescription(leadItem.getEquipmentDescription())
            .specialRequirements(leadItem.getSpecialRequirements())
            .itemStatus(leadItem.getItemStatus())
            .createdAgo(buildCreatedAgo(leadItem.getCreatedDate()))
            .jobStartDate(DateTimeUtils.formatDate(leadItem.getRentalStartDate(), DateTimeUtils.DATE_FORMAT_1))
            .jobEndDate(DateTimeUtils.formatDate(leadItem.getRentalEndDate(), DateTimeUtils.DATE_FORMAT_1))
            .leadId(lead.getLeadId())
            .leadNumber(lead.getLeadNumber())
            .city(jobsiteAddress != null ? jobsiteAddress.getCity() : null)
            .state(jobsiteAddress != null ? jobsiteAddress.getState() : null)
            .addressLine1(jobsiteAddress != null ? jobsiteAddress.getAddressLine() : null)
            .pincode(jobsiteAddress != null ? jobsiteAddress.getPincode() : null)
            .productId(product != null ? product.getId() : null)
            .productName(product != null ? product.getName() : null)
            .productDescription(product != null ? product.getDescription() : null)
            .minCapacity(product != null ? product.getMinCapacity() : null)
            .maxCapacity(product != null ? product.getMaxCapacity() : null)
            .capacityUnit(product != null ? product.getCapacityUnit() : null)
            .brand(masterEquipment != null ? masterEquipment.getBrand() : null)
            .model(masterEquipment != null ? masterEquipment.getModel() : null)
            .build();
    }
}
