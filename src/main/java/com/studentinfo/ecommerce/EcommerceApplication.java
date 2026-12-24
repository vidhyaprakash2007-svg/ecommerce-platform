package com.studentinfo.ecommerce;

import jakarta.persistence.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
public class EcommerceApplication {
    public static void main(String[] args) { SpringApplication.run(EcommerceApplication.class, args); }

    @Bean
    CommandLineRunner init(ProductRepo repo) {
        return args -> {
            repo.save(new Product("VP Wireless Headphones", "Electronics", 2999.0, "Noise-cancelling Bluetooth 5.3"));
            repo.save(new Product("VP Smart Fitness Watch", "Wearables", 1999.0, "AMOLED display with SpO2 tracker"));
            repo.save(new Product("VP Mechanical Keyboard", "Accessories", 2499.0, "RGB backlit tactile switches"));
            repo.save(new Product("VP Aluminum Laptop Stand", "Office", 899.0, "Ergonomic adjustable cooling stand"));
        };
    }
}

@Entity
class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name, category, description;
    private Double price;
    public Product() {}
    public Product(String name, String category, Double price, String description) {
        this.name = name; this.category = category; this.price = price; this.description = description;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public Double getPrice() { return price; }
    public String getDescription() { return description; }
}

interface ProductRepo extends JpaRepository<Product, Long> {}

@Controller
class ShopController {
    private final ProductRepo repo;
    private final List<Product> cart = new ArrayList<>();
    private final List<String> orders = new ArrayList<>();
    public ShopController(ProductRepo repo) { this.repo = repo; }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", repo.findAll());
        model.addAttribute("cart", cart);
        model.addAttribute("total", cart.stream().mapToDouble(Product::getPrice).sum());
        model.addAttribute("orders", orders);
        return "index";
    }

    @PostMapping("/add/{id}")
    public String addToCart(@PathVariable Long id) { repo.findById(id).ifPresent(cart::add); return "redirect:/"; }

    @PostMapping("/product/new")
    public String addProduct(@RequestParam String name, @RequestParam String category, @RequestParam Double price, @RequestParam String description) {
        repo.save(new Product(name, category, price, description)); return "redirect:/";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam String customer) {
        if (!cart.isEmpty()) {
            double total = cart.stream().mapToDouble(Product::getPrice).sum();
            orders.add("VP Order - " + customer + " | Items: " + cart.size() + " | Total: Rs. " + total);
            cart.clear();
        }
        return "redirect:/";
    }
}
