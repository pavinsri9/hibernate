package com.demo.SimpleWebApp.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer productID;

    private String productName;

    private Integer price;

    public Product() {}

    public Product(Integer productID, String productName, Integer price) {
        this.productID = productID;
        this.productName = productName;
        this.price = price;
    }

    // getters and setters
    public Integer getProductID() { return productID; }
    public void setProductID(Integer productID) { this.productID = productID; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }

    @Override
    public String toString() {
        return "Product{" + "productID=" + productID + ", productName='" + productName + '\'' + ", price=" + price + '}';
    }
}
