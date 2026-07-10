package vip.gruhasti.pen2paper.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.gruhasti.pen2paper.dto.AddCartItemRequest;
import vip.gruhasti.pen2paper.dto.UpdateCartItemRequest;
import vip.gruhasti.pen2paper.model.CartItem;
import vip.gruhasti.pen2paper.service.CartService;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public List<CartItem> getCart(Authentication authentication) {
        return cartService.getItems(authentication.getName());
    }

    @PostMapping("/items")
    public List<CartItem> addItem(Authentication authentication, @Valid @RequestBody AddCartItemRequest req) {
        return cartService.addItem(authentication.getName(), req);
    }

    @PutMapping("/items/{itemId}")
    public List<CartItem> updateItem(Authentication authentication, @PathVariable String itemId,
                                      @Valid @RequestBody UpdateCartItemRequest req) {
        return cartService.updateItem(authentication.getName(), itemId, req.getQty());
    }

    @DeleteMapping("/items/{itemId}")
    public List<CartItem> removeItem(Authentication authentication, @PathVariable String itemId) {
        return cartService.removeItem(authentication.getName(), itemId);
    }
}
