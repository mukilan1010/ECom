package com.mukil.Ecom.controller;


import com.mukil.Ecom.model.Product;
import com.mukil.Ecom.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin


public class ProductController {


    @Autowired
    private ProductService productService;
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts(){

        return new ResponseEntity<>(productService.getAllProduct(), HttpStatus.ACCEPTED);

    }

    @GetMapping("/product/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable int id){

        Product product=productService.getProductById(id);

        if(product!=null){
            return new ResponseEntity<>(product,HttpStatus.OK);

        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }

    @GetMapping("/product/{productId}/image")
    public ResponseEntity<byte[]> getImageByProdcut(@PathVariable int productId){
        Product product=productService.getProductById(productId);
        if(product!=null){
            return new ResponseEntity<>(product.getImageData(),HttpStatus.OK);

        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);


    }


    @PostMapping(value="/product", consumes = {"multipart/form-data"})
    public ResponseEntity<?> addProduct(@RequestPart("product") Product product, @RequestPart("image") MultipartFile image){
        Product saved= null;
        try {
            saved= productService.addProduct(product,image);
            return new ResponseEntity<>(saved,HttpStatus.CREATED);
        } catch (IOException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.CREATED);
        }


    }



    @PutMapping(value = "/product/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<?> updateProduct(@PathVariable int id,@RequestPart("product") Product product, @RequestPart("image") MultipartFile image){
        Product updated= null;
        try {
            updated= productService.updateProduct(id,product,image);
            return new ResponseEntity<>(updated,HttpStatus.CREATED);
        } catch (IOException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.NOT_FOUND);
        }
    }




    @DeleteMapping("/product/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable int id){
        Product product=productService.getProductById(id);

        if(product!=null){
            productService.deleteProduct(id);
            return new ResponseEntity<>("Deleted Successfully",HttpStatus.FOUND);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }


}
