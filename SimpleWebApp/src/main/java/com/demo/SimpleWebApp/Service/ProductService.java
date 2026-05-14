package com.demo.SimpleWebApp.Service;

import com.demo.SimpleWebApp.Model.Product;
import com.demo.SimpleWebApp.Repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    ProductRepository repo;

    public List<Product> getProducts() {
        return repo.findAll();
    }

    public Product getProductId(int prodId) {
        return repo.findById(prodId).orElse(new Product(0, "no product", 0));
    }

    public void addProduct(Product prod) {
        repo.save(prod);
    }

    public void updateProduct(Product prod) {
        repo.save(prod);
    }

    public void deleteProduct(int prodID) {
        repo.deleteById(prodID);
    }
}
