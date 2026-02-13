package com.bidforsure.tools.categories.services;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.repositories.SubcategoryRepo;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductPrice;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class SubcategoryServiceImpl implements SubcategoryService {
    private SubcategoryRepo subcategoryRepo;


    public Subcategory getByName(String name) {
        return this.subcategoryRepo.findByName(name);
    }

    @Override
    public boolean addUpdate(String name, String description, long categoryId, MultipartFile image) {
        try {
            Subcategory subcategory = new Subcategory();
            subcategory.setName(name.trim());
            subcategory.setDescription(description.trim());
            subcategory.setCategory(new Category(categoryId));
            subcategory.setImageName("subcategory" + FileUtils.fileName(Objects.requireNonNull(image.getOriginalFilename())));
            subcategory.setImageType(image.getContentType());
            subcategory.setImage(FileUtils.compressFile(image.getBytes()));
            this.subcategoryRepo.save(subcategory);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public Page<Subcategory> searchSubcategory(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        if (searchRequest.getKeyword().isEmpty())
            return this.subcategoryRepo.findAll(pageable);
        else
            return this.subcategoryRepo.findAllByNameContainingIgnoreCase(searchRequest.getKeyword(), pageable);
    }

    @Override
    public Subcategory getById(long subcategoryId) {
        return this.subcategoryRepo.findById(subcategoryId).orElse(null);
    }

    @Override
    public Page<Subcategory> getByCategory(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        Page<Subcategory> subcategories = this.subcategoryRepo.findAllByCategory(new Category(searchRequest.getCategoryId()), pageable);
        // Calculate priceStartsFrom for each subcategory
        subcategories.getContent().forEach(this::calculatePriceStartsFrom);
        return subcategories;
    }

    @Override
    public Page<Subcategory> getAll(int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        return this.subcategoryRepo.findAll(pageable);
    }

    @Override
    public Page<Subcategory> getAllByCategory(long categoryId,int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        Page<Subcategory> subcategories = this.subcategoryRepo.findAllByCategory(new Category(categoryId), pageable);
        // Calculate priceStartsFrom for each subcategory
        subcategories.getContent().forEach(this::calculatePriceStartsFrom);
        return subcategories;
    }

    @Override
    public void deleteCategory(long subcategoryId) {
        this.subcategoryRepo.deleteById(subcategoryId);
    }

    @Override
    public void update(Subcategory subcategory) {
        this.subcategoryRepo.save(subcategory);
    }

    /**
     * Calculate priceStartsFrom (minimum amountDaily) from products in subcategory
     * Sets the transient field on the Subcategory entity
     * Note: Products need to be loaded (not lazy) for this to work
     */
    private void calculatePriceStartsFrom(Subcategory subcategory) {
        try {
            // Access products to trigger lazy loading if needed
            List<Product> products = subcategory.getProducts();
            if (products == null || products.isEmpty()) {
                subcategory.setPriceStartsFrom(null);
                return;
            }

            // Get minimum amountDaily from all products' prices (only non-deleted)
            // @SQLRestriction on Product.prices already filters deleted prices
            Integer minPrice = products.stream()
                    .filter(product -> product.getPrices() != null && !product.getPrices().isEmpty())
                    .flatMap(product -> product.getPrices().stream())
                    .mapToInt(ProductPrice::getAmountDaily)
                    .min()
                    .orElse(-1);

            subcategory.setPriceStartsFrom(minPrice == -1 ? null : minPrice);
        } catch (Exception e) {
            // If products are not loaded (lazy loading issue), set to null
            subcategory.setPriceStartsFrom(null);
        }
    }
}
