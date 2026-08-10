package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;
import com.bidforsure.tools.supplier.dtos.SupplierResponseDTO;
import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.bidforsure.tools.supplier.models.SupplierEquipmentImages;
import com.bidforsure.tools.supplier.services.SupplierEquipmentService;
import com.bidforsure.tools.supplier.services.SupplierService;
import com.bidforsure.tools.utils.ResponseModel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier/admin")
@AllArgsConstructor
@Slf4j
public class AdminSupplierController {

    private final SupplierService supplierService;
    private final SupplierEquipmentService supplierEquipmentService;

    /**
     * List suppliers for admin verification inbox.
     * GET /api/v1/supplier/admin/all?status=PENDING
     */
    @Secured("ROLE_ADMIN")
    @GetMapping("/all")
    public ResponseEntity<?> getAllSuppliers(@RequestParam(required = false) VerificationStatus status) {
        try {
            List<SupplierResponseDTO> suppliers = supplierService.getAllSuppliers(status);
            return ResponseModel.success("Suppliers retrieved successfully", suppliers);
        } catch (Exception e) {
            log.error("Admin supplier list failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Supplier detail for admin review (GST, categories, bank, equipment + image metadata).
     * GET /api/v1/supplier/admin/{supplierId}
     */
    @Secured("ROLE_ADMIN")
    @GetMapping("/{supplierId}")
    public ResponseEntity<?> getSupplierDetails(@PathVariable long supplierId) {
        try {
            SupplierResponseDTO supplier = supplierService.getSupplierAdminDetails(supplierId);
            return ResponseModel.success("Supplier details retrieved", supplier);
        } catch (Exception e) {
            log.error("Admin supplier detail failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Stream a single equipment image/document for admin verification.
     * Loads one LOB on demand — not bundled into supplier detail.
     * GET /api/v1/supplier/admin/images/{imageId}
     */
    @Secured("ROLE_ADMIN")
    @GetMapping("/images/{imageId}")
    public ResponseEntity<?> getSupplierImage(@PathVariable long imageId) {
        try {
            SupplierEquipmentImages image = supplierService.getEquipmentImageById(imageId);
            MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
            if (image.getContentType() != null && !image.getContentType().isBlank()) {
                mediaType = MediaType.parseMediaType(image.getContentType());
            }
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" +
                    (image.getFileName() != null ? image.getFileName() : "file") + "\"")
                .contentType(mediaType)
                .body(image.getImageData());
        } catch (Exception e) {
            log.error("Admin image fetch failed: {}", e.getMessage());
            // Client Accept is often image/* — force JSON so error maps don't trip HttpMessageNotWritableException
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                    "status", "fail",
                    "message", e.getMessage() != null ? e.getMessage() : "Image not found"));
        }
    }

    /**
     * Mark supplier as needing more information from admin review.
     * PUT /api/v1/supplier/admin/{supplierId}/needs-info?notes=...
     */
    @Secured("ROLE_ADMIN")
    @PutMapping("/{supplierId}/needs-info")
    public ResponseEntity<?> requestMoreInfo(@PathVariable long supplierId,
                                             @RequestParam String notes) {
        try {
            SupplierResponseDTO supplier = supplierService.requestMoreInfo(supplierId, notes);
            return ResponseModel.success("Supplier marked as needs info", supplier);
        } catch (Exception e) {
            log.error("Admin needs-info failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Verify supplier equipment (docs/images reviewed).
     * PUT /api/v1/supplier/admin/equipment/{equipmentId}/verify
     */
    @Secured("ROLE_ADMIN")
    @PutMapping("/equipment/{equipmentId}/verify")
    public ResponseEntity<?> verifyEquipment(@PathVariable long equipmentId) {
        try {
            SupplierEquipmentDTO equipment = supplierEquipmentService.verifyEquipment(equipmentId);
            return ResponseModel.success("Equipment verified successfully", equipment);
        } catch (Exception e) {
            log.error("Admin equipment verify failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Reject / un-verify supplier equipment. Notes optional (recommended for ops clarity).
     * PUT /api/v1/supplier/admin/equipment/{equipmentId}/reject?notes=...
     */
    @Secured("ROLE_ADMIN")
    @PutMapping("/equipment/{equipmentId}/reject")
    public ResponseEntity<?> rejectEquipment(@PathVariable long equipmentId,
                                             @RequestParam(required = false) String notes) {
        try {
            SupplierEquipmentDTO equipment = supplierEquipmentService.rejectEquipment(equipmentId, notes);
            return ResponseModel.success("Equipment rejected successfully", equipment);
        } catch (Exception e) {
            log.error("Admin equipment reject failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}
