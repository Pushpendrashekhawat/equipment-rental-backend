package com.bidforsure.tools.products.services;

import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductPrice;
import com.bidforsure.tools.products.models.Variants;
import com.bidforsure.tools.products.repositories.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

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
    public ProductPrice saveProductPrice(ProductPrice productPrice) {
        return this.productPriceRepo.save(productPrice);
    }

    @Override
    public Product getById(long productId) {
        return this.productRepo.findById(productId).orElse(null);
    }
}
