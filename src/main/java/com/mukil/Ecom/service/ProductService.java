package com.mukil.Ecom.service;


import com.mukil.Ecom.model.Product;
import com.mukil.Ecom.repo.Productrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


@Service
public class ProductService {

    @Autowired
    private Productrepo productrepo;


    public List<Product> getAllProduct(){
        return productrepo.findAll();
    }

    public Product getProductById(int id) {
        return productrepo.findById(id).orElse(null);
    }



    public Product addProduct(Product product, MultipartFile image) throws IOException {

        product.setImageName(image.getName());
        product.setImageType(image.getContentType());
        product.setImageData(image.getBytes());

        return productrepo.save(product);
    }

    public Product updateProduct(int id, Product product, MultipartFile image) throws IOException {
        Product existing = productrepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id " + id));

        existing.setName(product.getName());
        existing.setDescription(product.getDescription());
        existing.setBrand(product.getBrand());
        existing.setPrice(product.getPrice());
        existing.setCategory(product.getCategory());
        existing.setReleaseDate(product.getReleaseDate());
        existing.setProductAvailable(product.isProductAvailable());
        existing.setStockQuantity(product.getStockQuantity());

        if (image != null && !image.isEmpty()) {
            existing.setImageName(image.getOriginalFilename());
            existing.setImageType(image.getContentType());
            existing.setImageData(image.getBytes());
        }

        return productrepo.save(existing);
    }

    public void deleteProduct(int id) {
        productrepo.deleteById(id);
    }
}
