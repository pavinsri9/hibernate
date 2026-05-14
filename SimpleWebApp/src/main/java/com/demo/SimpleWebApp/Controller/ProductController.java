package com.demo.SimpleWebApp.Controller;

import com.demo.SimpleWebApp.Model.Product;
import com.demo.SimpleWebApp.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
public class ProductController {

    @Autowired
    ProductService service;
    @GetMapping("/product")
    public List<Product> product()
    {
        return service.getProducts();
    }

    @GetMapping("/product/{prodId}")
    public Product getProductId(@PathVariable int prodId)
    {
        return service.getProductId(prodId);
    }

    @PostMapping("/product")
    public void addProduct(@RequestBody Product prod)
    {
        service.addProduct(prod);
    }
    @PutMapping("/product/{prodId}")
    public void updateProduct(@PathVariable  int prodId,@RequestBody Product prod)
    {
        prod.setProductID(prodId);
        service.updateProduct(prod);
    }

    @DeleteMapping("/product/{prodID}")
    public void deleteProduct(@PathVariable int prodID)
    {
        service.deleteProduct(prodID);
    }
}
