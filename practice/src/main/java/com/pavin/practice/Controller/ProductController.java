package com.pavin.practice.Controller;

import com.pavin.practice.Model.Product;
import com.pavin.practice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProductController {


    @Autowired
    ProductService service;

    @GetMapping("/home")
    public  String first()
    {
        return "My first web page";
    }

    @GetMapping("/product")
    public List<Product> getProducts( )
    {
       return service.getProduct();
    }

    @GetMapping("/product/{prodID}")
    public Product GetProductByID(@PathVariable int prodID)
    {
        return service.GetProductByID(prodID);
    }
    @PostMapping("/product")
    public void addProduct(@RequestBody List <Product> prod)
    {
        service.addProduct(prod);
    }
    @PutMapping("/product")
    public void updateProduct( @RequestBody Product prod)
    {
        service.updateProduct(prod);
    }

    @DeleteMapping("/product/{prodId}")
    public void deleteProduct(@PathVariable  int  prodId)
    {
        service.deleteProduct(prodId);
    }

}
