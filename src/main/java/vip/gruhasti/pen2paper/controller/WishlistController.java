package vip.gruhasti.pen2paper.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.gruhasti.pen2paper.dto.AddWishlistItemRequest;
import vip.gruhasti.pen2paper.dto.WishlistItemDto;
import vip.gruhasti.pen2paper.service.WishlistService;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public List<WishlistItemDto> getWishlist(Authentication authentication) {
        return wishlistService.getItems(authentication.getName());
    }

    @PostMapping("/items")
    public List<WishlistItemDto> addItem(Authentication authentication, @Valid @RequestBody AddWishlistItemRequest req) {
        return wishlistService.addItem(authentication.getName(), req);
    }

    @DeleteMapping("/items/{productId}")
    public List<WishlistItemDto> removeItem(Authentication authentication, @PathVariable String productId) {
        return wishlistService.removeItem(authentication.getName(), productId);
    }
}
