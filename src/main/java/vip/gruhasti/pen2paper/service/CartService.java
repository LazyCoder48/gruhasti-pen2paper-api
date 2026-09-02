package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.AddCartItemRequest;
import vip.gruhasti.pen2paper.model.Cart;
import vip.gruhasti.pen2paper.model.CartItem;
import vip.gruhasti.pen2paper.model.Category;
import vip.gruhasti.pen2paper.model.GiftHamperItem;
import vip.gruhasti.pen2paper.model.Product;
import vip.gruhasti.pen2paper.model.VariantOption;
import vip.gruhasti.pen2paper.repository.CartRepository;
import vip.gruhasti.pen2paper.repository.CategoryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CategoryRepository categoryRepository;
    private final ProductService productService;

    public List<CartItem> getItems(String userId) {
        return getOrCreateCart(userId).getItems();
    }

    public List<CartItem> addItem(String userId, AddCartItemRequest req) {
        Product product = productService.getEntityById(req.getProductId());
        VariantOption variant = product.getVariants().stream()
                .filter(v -> v.getLabel().equals(req.getVariant()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown variant"));

        Cart cart = getOrCreateCart(userId);
        String itemId = product.getId() + "__" + variant.getLabel();
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQty(existing.getQty() + req.getQty());
        } else {
            String image = product.getImages().isEmpty() ? "" : product.getImages().get(0);
            String category = product.getCategoryId() == null ? null
                    : categoryRepository.findById(product.getCategoryId()).map(Category::getName).orElse(null);
            cart.getItems().add(new CartItem(
                    itemId, product.getId(), product.getName(), variant.getLabel(),
                    variant.getPrice(), req.getQty(), image, category, List.of()
            ));
        }

        return cartRepository.save(cart).getItems();
    }

    public List<CartItem> addHamperItem(String userId, String hamperId, List<GiftHamperItem> items, int qty, String image) {
        Cart cart = getOrCreateCart(userId);
        double unitPrice = items.stream().mapToDouble(GiftHamperItem::getPrice).sum();
        String name = "Gift Hamper (" + items.size() + " items)";

        cart.getItems().add(new CartItem(
                "hamper__" + hamperId, null, name, "", unitPrice, qty, image, "Gift Hamper", items
        ));

        return cartRepository.save(cart).getItems();
    }

    public List<CartItem> updateItem(String userId, String itemId, int qty) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        item.setQty(Math.max(1, qty));
        return cartRepository.save(cart).getItems();
    }

    public List<CartItem> removeItem(String userId, String itemId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return cartRepository.save(cart).getItems();
    }

    private Cart getOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUserId(userId);
            return cartRepository.save(cart);
        });
    }
}
