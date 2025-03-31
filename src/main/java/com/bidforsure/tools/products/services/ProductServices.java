package com.bidforsure.tools.products.services;

import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductPrice;
import com.bidforsure.tools.products.models.Variants;

public interface ProductServices {
    Product saveProduct(Product product);

    Variants saveVariant(Variants newVariant);

    ProductPrice saveProductPrice(ProductPrice productPrice);

    Product getById(long productId);
}
