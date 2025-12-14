package com.compshop.controller;

import com.compshop.model.Product;
import com.compshop.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ProductRepository productRepository;

    public CartController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /* =========================
       ВСПОМОГАТЕЛЬНЫЙ МЕТОД
     ========================= */
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    /* =========================
       СТРАНИЦА КОРЗИНЫ
     ========================= */
    @GetMapping
    public String cart(HttpSession session, Model model) {

        Map<Long, Integer> cart = getCart(session);
        Map<Product, Integer> cartProducts = new HashMap<>();

        double total = 0;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Product product = productRepository
                    .findById(entry.getKey())
                    .orElse(null);

            if (product != null) {
                cartProducts.put(product, entry.getValue());
                total += product.getPrice() * entry.getValue();
            }
        }

        model.addAttribute("cartProducts", cartProducts);
        model.addAttribute("total", total);

        return "cart";
    }

    /* =========================
       ДОБАВИТЬ ТОВАР
     ========================= */
    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            HttpSession session) {

        Map<Long, Integer> cart = getCart(session);
        cart.put(productId, cart.getOrDefault(productId, 0) + 1);

        return "redirect:/cart";
    }

    /* =========================
       УВЕЛИЧИТЬ КОЛ-ВО
     ========================= */
    @PostMapping("/inc")
    public String increase(@RequestParam Long productId,
                           HttpSession session) {

        Map<Long, Integer> cart = getCart(session);
        cart.put(productId, cart.getOrDefault(productId, 0) + 1);

        return "redirect:/cart";
    }

    /* =========================
       УМЕНЬШИТЬ КОЛ-ВО
     ========================= */
    @PostMapping("/dec")
    public String decrease(@RequestParam Long productId,
                           HttpSession session) {

        Map<Long, Integer> cart = getCart(session);
        int qty = cart.getOrDefault(productId, 0);

        if (qty <= 1) {
            cart.remove(productId);
        } else {
            cart.put(productId, qty - 1);
        }

        return "redirect:/cart";
    }

    /* =========================
       УДАЛИТЬ ТОВАР
     ========================= */
    @PostMapping("/remove")
    public String remove(@RequestParam Long productId,
                         HttpSession session) {

        Map<Long, Integer> cart = getCart(session);
        cart.remove(productId);

        return "redirect:/cart";
    }

    /* =========================
       ОЧИСТИТЬ КОРЗИНУ
     ========================= */
    @GetMapping("/clear")
    public String clear(HttpSession session) {
        session.removeAttribute("cart");
        return "redirect:/cart";
    }

    /* =========================
       ОФОРМЛЕНИЕ ЗАКАЗА
     ========================= */
    @PostMapping("/checkout")
    public String checkout(HttpSession session) {
        session.removeAttribute("cart");
        return "checkout";
    }

    /* =========================
       СЧЁТЧИК ДЛЯ ШАПКИ
     ========================= */
    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {
        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("cart");

        if (cart == null) return 0;

        return cart.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }
}
