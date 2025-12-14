package com.compshop.controller;

import com.compshop.model.Product;
import com.compshop.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", service.getAll());
        return "index";
    }

    @GetMapping("/product/{id}")
    public String productPage(@PathVariable Long id, Model model) {
        model.addAttribute("product", service.get(id));
        return "product";
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        model.addAttribute("products", service.getAll());
        model.addAttribute("productForm", new Product());
        return "admin";
    }

    @PostMapping("/admin/add")
    public String addProduct(@ModelAttribute Product product) {
        service.save(product);
        return "redirect:/admin";
    }

    @GetMapping("/admin/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/admin";
    }
}
