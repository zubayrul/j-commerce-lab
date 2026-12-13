package com.rezaur.main;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.ArrayList;

@Controller
public class DemoController {

    private final ArrayList productList = new ArrayList();
    private int nextId = 4;

    public DemoController() {
        productList.add(new Product(1, "ASUS Vivobook Laptop", "Electronics", 65000, 8));
        productList.add(new Product(2, "Wireless Noise Headphones", "Audio", 2500, 15));
        productList.add(new Product(3, "Amoled Smartwatch", "Wearables", 4200, 4));
    }

    @GetMapping("/")
    public String dashboard(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false, defaultValue = "All") String category,
            Model model) {

        ArrayList filteredList = new ArrayList();
        int totalValue = 0;
        int lowStockCount = 0;

        String keyLower = keyword.trim().toLowerCase();

        for (Object obj : productList) {
            Product p = (Product) obj;
            totalValue += p.getPrice() * p.getStock();
            if (p.getStock() <= 5) {
                lowStockCount++;
            }

            boolean matchCategory = "All".equalsIgnoreCase(category) || p.getCategory().equalsIgnoreCase(category);
            boolean matchKeyword = keyLower.isEmpty() || p.getName().toLowerCase().contains(keyLower);

            if (matchCategory && matchKeyword) {
                filteredList.add(p);
            }
        }

        model.addAttribute("products", filteredList);
        model.addAttribute("totalProducts", productList.size());
        model.addAttribute("totalValue", totalValue);
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        return "dashboard";
    }

    @PostMapping("/add-product")
    public String addProduct(
            @RequestParam String name,
            @RequestParam String category,
            @RequestParam int price,
            @RequestParam int stock) {

        int safePrice = Math.max(price, 0);
        int safeStock = Math.max(stock, 0);
        productList.add(new Product(nextId++, name.trim(), category.trim(), safePrice, safeStock));
        return "redirect:/";
    }

    @PostMapping("/delete-product")
    public String deleteProduct(@RequestParam int id) {
        for (int i = 0; i < productList.size(); i++) {
            Product p = (Product) productList.get(i);
            if (p.getId() == id) {
                productList.remove(i);
                break;
            }
        }
        return "redirect:/";
    }

    @GetMapping("/products")
    @ResponseBody
    public Object[] productsApi() {
        return productList.toArray();
    }
}
