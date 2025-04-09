package com.bidforsure.tools.products.services;

import com.bidforsure.tools.products.models.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductServices {
    Product saveProduct(Product product);

    Variants saveVariant(Variants newVariant);

    ProductPrice saveProductPriceList(ProductPrice productPrice);

    Product getById(long productId);

    List<ProductPrice> saveProductPriceList(List<ProductPrice> productPriceList);

    List<ProductImages> saveProductsImages(List<ProductImages> productImages);

    List<VariantImages> saveVariantImages(MultipartFile[] variantImages);

    ProductImages getProductImageById(long imageId);

    VariantImages getVariantImageById(long imageId);

    List<Variants> getVariantByProductId(long productId);

    Variants getVariantId(long variantId);

    List<ProductPrice> getPricesByVariantId(long variantId);

    ProductPrice getPriceDetailId(long priceId);
}
