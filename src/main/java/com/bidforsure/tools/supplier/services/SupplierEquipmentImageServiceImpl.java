package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageRequestDTO;
import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageResponseDTO;
import com.bidforsure.tools.supplier.enums.ImageType;
import com.bidforsure.tools.supplier.mapper.SupplierDataMapper;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.models.SupplierEquipmentImages;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentImagesRepository;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.supplier.util.SupplierUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentImageServiceImpl implements SupplierEquipmentImageService {

    private final SupplierEquipmentImagesRepository imageRepository;
    private final SupplierEquipmentRepository equipmentRepository;
    private final SupplierRepository supplierRepository;

    @Override
    @Transactional
    public void uploadDocuments(long equipmentId, MultipartFile rcDocument, MultipartFile insuranceDocument) throws IOException {
        SupplierEquipment equipment = equipmentRepository.findById(equipmentId).orElseThrow(() ->
            new RuntimeException("Equipment not found"));
        List<SupplierEquipmentImages> existingDocuments = imageRepository.findByEquipmentAndImageTypeInAndIsDeletedFalse(equipment, List.of(ImageType.RC, ImageType.INSURANCE));
        boolean rcExists = existingDocuments.stream().anyMatch(image -> ImageType.RC.equals(image.getImageType()));
        boolean insuranceExists = existingDocuments.stream().anyMatch(image -> ImageType.INSURANCE.equals(image.getImageType()));
        if(rcExists || insuranceExists) {
            throw new RuntimeException("RC or insurance documents already exist for this equipment. Please delete existing documents before uploading new ones.");
        }
        if (rcDocument != null && !rcDocument.isEmpty()) {
            saveImage(equipment, rcDocument, ImageType.RC);
        }
        if (insuranceDocument != null && !insuranceDocument.isEmpty()) {
            saveImage(equipment, rcDocument, ImageType.INSURANCE);
        }
    }

    @Override
    @Transactional
    public void uploadProductImages(long equipmentId, List<MultipartFile> images) throws IOException {
        SupplierEquipment equipment = equipmentRepository.findById(equipmentId).orElseThrow(() ->
                new RuntimeException("Equipment not found"));
        for (MultipartFile file : images) {
            if (file.isEmpty()) {
                continue;
            }
            saveImage(equipment, file, ImageType.PRODUCT);
            Supplier supplier = equipment.getSupplier();
            if (supplier.getEquipment().size() == 1) {
                SupplierUtil.setProfileCompletion(equipment.getSupplier());
                supplierRepository.save(supplier);
            }
        }
    }

    @Transactional
    @Override
    public List<SupplierEquipmentImageResponseDTO> getEquipmentImagesByTypes(SupplierEquipmentImageRequestDTO requestDTO) {
        SupplierEquipment equipment = equipmentRepository.findById(requestDTO.getEquipmentId()).orElseThrow(() ->
                new RuntimeException("Equipment not found"));
        List<SupplierEquipmentImages> images = imageRepository.findByEquipmentAndImageTypeInAndIsDeletedFalse(equipment, requestDTO.getImageTypes());
        return images.stream().map(SupplierDataMapper::convertToEquipmentImageDTO).toList();
    }

    @Transactional
    @Override
    public void deleteImage(long imageId) {
        SupplierEquipmentImages image = imageRepository.findById(imageId).orElseThrow(() -> new RuntimeException("Image not found"));
        if (Boolean.TRUE.equals(image.getIsDeleted())) {
            throw new RuntimeException("Image already deleted");
        }
        image.setIsDeleted(true);
        imageRepository.save(image);
    }

    private void saveImage(SupplierEquipment equipment, MultipartFile file, ImageType imageType) throws IOException {
        SupplierEquipmentImages image = new SupplierEquipmentImages();
        image.setEquipment(equipment);
        image.setImageData(file.getBytes());
        image.setFileName(file.getOriginalFilename());
        image.setContentType(file.getContentType());
        image.setImageType(imageType);
        image.setUploadedDate(LocalDateTime.now());
        image.setIsDeleted(false);
        imageRepository.save(image);
    }
}

