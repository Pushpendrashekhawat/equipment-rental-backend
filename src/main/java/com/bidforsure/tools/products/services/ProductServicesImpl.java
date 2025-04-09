package com.bidforsure.tools.products.services;

import com.bidforsure.tools.products.models.*;
import com.bidforsure.tools.products.repositories.*;
import com.bidforsure.tools.utils.FileUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ProductServicesImpl implements ProductServices{
    private ProductRepo productRepo;
    private VariantsRepo variantsRepo;
    private ProductPriceRepo productPriceRepo;
    private ProductImagesRepo productImagesRepo;
    private VariantImagesRepo variantImagesRepo;

    @Override
    public Product saveProduct(Product product) {

        return this.productRepo.save(product);
    }

    @Override
    public Variants saveVariant(Variants newVariant) {
        return this.variantsRepo.save(newVariant);
    }

    @Override
    public ProductPrice saveProductPriceList(ProductPrice productPrice) {
        return this.productPriceRepo.save(productPrice);
    }

    @Override
    public Product getById(long productId) {
        return this.productRepo.findById(productId).orElse(null);
    }

    @Override
    public List<ProductPrice> saveProductPriceList(List<ProductPrice> productPriceList) {
        return this.productPriceRepo.saveAllAndFlush(productPriceList);
    }

    @Override
    public List<ProductImages> saveProductsImages(List<ProductImages> productImages) {
        return this.productImagesRepo.saveAllAndFlush(productImages);
    }

    @Override
    public List<VariantImages> saveVariantImages(MultipartFile[] variantImages) {
        try {
            List<VariantImages> variantImagesList = new ArrayList<>();
            for (MultipartFile item : variantImages) {
                VariantImages priImg = new VariantImages();
                priImg.setImageName(item.getOriginalFilename());
                priImg.setImageType(item.getContentType());
                priImg.setImage(FileUtils.compressFile(item.getBytes()));
                variantImagesList.add(priImg);
            }
            return this.variantImagesRepo.saveAllAndFlush(variantImagesList);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ProductImages getProductImageById(long imageId) {
        return this.productImagesRepo.findById(imageId).orElse(null);
    }

    @Override
    public VariantImages getVariantImageById(long imageId) {
        return this.variantImagesRepo.findById(imageId).orElse(null);
    }

    @Override
    public List<Variants> getVariantByProductId(long productId) {
        return this.variantsRepo.findAllByProduct(new Product(productId));
    }

    @Override
    public Variants getVariantId(long variantId) {
        return this.variantsRepo.findById(variantId).orElse(null);
    }

    @Override
    public List<ProductPrice> getPricesByVariantId(long variantId) {
        return this.productPriceRepo.findAllByVariant(new Variants(variantId));
    }

    @Override
    public ProductPrice getPriceDetailId(long priceId) {
        return this.productPriceRepo.findById(priceId).orElse(null);
    }
}
