package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageDTO;
import com.bidforsure.tools.supplier.enums.ImageType;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.models.SupplierEquipmentImages;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentImagesRepository;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentImageServiceImpl implements SupplierEquipmentImageService {

    private final SupplierEquipmentImagesRepository imageRepository;
    private final SupplierEquipmentRepository equipmentRepository;

    @Override
    @Transactional
    public SupplierEquipmentImageDTO addImage(long equipmentId, SupplierEquipmentImageDTO imageDTO) {
        log.info("Adding image for equipment: {}", equipmentId);

        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));

        SupplierEquipmentImages image = new SupplierEquipmentImages();
        image.setEquipment(equipment);
        image.setImageUrl(imageDTO.getImageUrl());
        image.setImageType(ImageType.valueOf(imageDTO.getImageType()));
        image.setDisplayOrder(imageDTO.getDisplayOrder() != null ? imageDTO.getDisplayOrder() : 0);
        image.setUploadedDate(LocalDateTime.now());
        image.setIsDeleted(false);

        SupplierEquipmentImages saved = imageRepository.save(image);
        log.info("Image added for equipment: {} with ID: {}", equipmentId, saved.getImageId());
        return mapToDTO(saved);
    }

    @Override
    public SupplierEquipmentImageDTO getImage(long imageId) {
        log.info("Fetching image: {}", imageId);

        SupplierEquipmentImages image = imageRepository.findById(imageId)
            .orElseThrow(() -> new RuntimeException("Image not found"));

        return mapToDTO(image);
    }

    @Override
    public List<SupplierEquipmentImageDTO> getEquipmentImages(long equipmentId) {
        log.info("Fetching images for equipment: {}", equipmentId);

        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));

        return imageRepository.findByEquipment(equipment)
            .stream()
            .filter(img -> !img.getIsDeleted())
            .map(this::mapToDTO)
            .toList();
    }

    @Override
    @Transactional
    public SupplierEquipmentImageDTO updateImage(long imageId, SupplierEquipmentImageDTO imageDTO) {
        log.info("Updating image: {}", imageId);

        SupplierEquipmentImages image = imageRepository.findById(imageId)
            .orElseThrow(() -> new RuntimeException("Image not found"));

        image.setImageUrl(imageDTO.getImageUrl());
        image.setImageType(ImageType.valueOf(imageDTO.getImageType()));
        image.setDisplayOrder(imageDTO.getDisplayOrder() != null ? imageDTO.getDisplayOrder() : 0);

        SupplierEquipmentImages updated = imageRepository.save(image);
        log.info("Image updated: {}", imageId);
        return mapToDTO(updated);
    }

    @Override
    @Transactional
    public void deleteImage(long imageId) {
        log.info("Deleting image: {}", imageId);

        SupplierEquipmentImages image = imageRepository.findById(imageId)
            .orElseThrow(() -> new RuntimeException("Image not found"));

        image.setIsDeleted(true);
        imageRepository.save(image);
        log.info("Image deleted (soft): {}", imageId);
    }

    private SupplierEquipmentImageDTO mapToDTO(SupplierEquipmentImages image) {
        SupplierEquipmentImageDTO dto = new SupplierEquipmentImageDTO();
        dto.setImageUrl(image.getImageUrl());
        dto.setImageType(image.getImageType().toString());
        dto.setDisplayOrder(image.getDisplayOrder());
        return dto;
    }
}

