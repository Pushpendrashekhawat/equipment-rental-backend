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
import com.bidforsure.tools.users.models.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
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
    public void uploadDocuments(User user, long equipmentId, List<MultipartFile> rcDocuments, List<MultipartFile> insuranceDocuments, List<MultipartFile> others) throws IOException {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierEquipment equipment = equipmentRepository.findByEquipmentIdAndSupplier(equipmentId, supplier).orElseThrow(() ->
            new RuntimeException("Equipment not found"));
        List<SupplierEquipmentImages> existingDocuments = imageRepository.findByEquipmentAndImageTypeInAndIsDeletedFalse(equipment, List.of(ImageType.RC, ImageType.INSURANCE));
        boolean rcExists = existingDocuments.stream().anyMatch(image -> ImageType.RC.equals(image.getImageType()));
        boolean insuranceExists = existingDocuments.stream().anyMatch(image -> ImageType.INSURANCE.equals(image.getImageType()));
        boolean otherExists = existingDocuments.stream().anyMatch(image -> ImageType.OTHER.equals(image.getImageType()));
        if (rcExists || insuranceExists || otherExists) {
            throw new RuntimeException("RC or insurance documents already exist for this equipment. Please delete existing documents before uploading new ones.");
        }
        saveImage(equipment, rcDocuments, ImageType.RC);
        saveImage(equipment, insuranceDocuments, ImageType.INSURANCE);
        saveImage(equipment, others, ImageType.OTHER);
    }

    @Override
    @Transactional
    public void updateDocuments(User user, long equipmentId, List<MultipartFile> rcDocuments, List<MultipartFile> insuranceDocuments, List<MultipartFile> others) throws IOException {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierEquipment equipment = equipmentRepository.findByEquipmentIdAndSupplier(equipmentId, supplier).orElseThrow(() ->
                new RuntimeException("Equipment not found"));
        List<SupplierEquipmentImages> existingDocuments = imageRepository.findByEquipmentAndImageTypeInAndIsDeletedFalse(equipment, List.of(ImageType.RC, ImageType.INSURANCE));
        boolean rcExists = existingDocuments.stream().anyMatch(image -> ImageType.RC.equals(image.getImageType()));
        boolean insuranceExists = existingDocuments.stream().anyMatch(image -> ImageType.INSURANCE.equals(image.getImageType()));
        boolean otherExists = existingDocuments.stream().anyMatch(image -> ImageType.OTHER.equals(image.getImageType()));
        if (rcExists && !CollectionUtils.isEmpty(rcDocuments)) {
            imageRepository.deleteAll(existingDocuments.stream().filter(image -> ImageType.RC.equals(image.getImageType())).toList());
        }
        if (insuranceExists && !CollectionUtils.isEmpty(insuranceDocuments)) {
            imageRepository.deleteAll(existingDocuments.stream().filter(image -> ImageType.INSURANCE.equals(image.getImageType())).toList());
        }
        if (otherExists && !CollectionUtils.isEmpty(others)) {
            imageRepository.deleteAll(existingDocuments.stream().filter(image -> ImageType.OTHER.equals(image.getImageType())).toList());
        }
        saveImage(equipment, rcDocuments, ImageType.RC);
        saveImage(equipment, insuranceDocuments, ImageType.INSURANCE);
        saveImage(equipment, others, ImageType.OTHER);
    }

    @Override
    @Transactional
    public void uploadProductImages(User user, long equipmentId, List<MultipartFile> images) throws IOException {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierEquipment equipment = equipmentRepository.findByEquipmentIdAndSupplier(equipmentId, supplier).orElseThrow(() ->
            new RuntimeException("Equipment not found"));
        saveImage(equipment, images, ImageType.PRODUCT);
        if (supplier.getEquipment().size() == 1) {
            SupplierUtil.setProfileCompletion(equipment.getSupplier());
            supplierRepository.save(supplier);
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
    public void deleteImage(User user, long imageId) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierEquipmentImages image = imageRepository.findByImageIdAndEquipmentSupplier(imageId, supplier).orElseThrow(() -> new RuntimeException("Image not found for supplier"));
        imageRepository.delete(image);
    }

    private void saveImage(SupplierEquipment equipment, List<MultipartFile> files, ImageType imageType) throws IOException {
        if (CollectionUtils.isEmpty(files)) {
            return;
        }
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                continue;
            }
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
}

