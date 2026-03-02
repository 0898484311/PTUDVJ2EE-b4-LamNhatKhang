package com.example.productcrud.controllers;

import com.example.productcrud.models.Category;
import com.example.productcrud.models.Product;
import com.example.productcrud.services.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    private void ensureCategory(Product product) {
        if (product.getCategory() == null) {
            product.setCategory(new Category());
        }
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("products", productService.getAll());
        return "products";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        Product product = new Product();
        ensureCategory(product);
        model.addAttribute("product", product);
        model.addAttribute("categories", productService.getAllCategories());
        return "create";
    }

    @PostMapping("/create")
    public String create(
            @Valid @ModelAttribute("product") Product product,
            BindingResult bindingResult,
            @RequestParam("imageFile") MultipartFile imageFile,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            ensureCategory(product);
            model.addAttribute("categories", productService.getAllCategories());
            return "create";
        }

        String savedFileName = productService.updateImage(imageFile);
        if (savedFileName != null) {
            product.setImage(savedFileName);
        }

        productService.add(product);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable int id, Model model) {
        return productService.get(id)
                .map(p -> {
                    ensureCategory(p);
                    model.addAttribute("product", p);
                    model.addAttribute("categories", productService.getAllCategories());
                    return "edit";
                })
                .orElse("redirect:/products");
    }

    @PostMapping("/edit")
    public String edit(
            @Valid @ModelAttribute("product") Product product,
            BindingResult bindingResult,
            @RequestParam("imageFile") MultipartFile imageFile,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            ensureCategory(product);
            model.addAttribute("categories", productService.getAllCategories());
            return "edit";
        }

        if (imageFile != null && !imageFile.isEmpty()) {
            String savedFileName = productService.updateImage(imageFile);
            if (savedFileName != null) {
                product.setImage(savedFileName);
            }
        }

        productService.update(product);
        return "redirect:/products";
    }
}

