package com.pavin.practice.service;

import com.pavin.practice.Model.Product;
import com.pavin.practice.Repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;



@Service
public class ProductService {

    @Autowired
    ProductRepo repo;

//    List<Product> list = new ArrayList<>(Arrays.asList(
//            new Product(101,"laptop", 80000),
//            new Product(102,"Phone",65000),
//            new Product(103,"Bag",2000)));


    public List<Product> getProduct() {
        return repo.findAll();
    }

    public Product GetProductByID(int prodID) {
       return repo.findById(prodID).orElse(new Product());
    }

    public void addProduct(List<Product> prod) {
         repo.saveAll(prod);
    }

    public void updateProduct(Product prod) {
        repo.save(prod);
    }


    public void deleteProduct(int prodId)
    {
        repo.deleteById(prodId);
    }
}
