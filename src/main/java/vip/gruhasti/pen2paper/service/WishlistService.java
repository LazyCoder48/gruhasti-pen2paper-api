package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vip.gruhasti.pen2paper.dto.AddWishlistItemRequest;
import vip.gruhasti.pen2paper.dto.WishlistItemDto;
import vip.gruhasti.pen2paper.model.Category;
import vip.gruhasti.pen2paper.model.VariantOption;
import vip.gruhasti.pen2paper.model.Wishlist;
import vip.gruhasti.pen2paper.model.WishlistItem;
import vip.gruhasti.pen2paper.repository.CategoryRepository;
import vip.gruhasti.pen2paper.repository.ProductRepository;
import vip.gruhasti.pen2paper.repository.WishlistRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductService productService;

    public List<WishlistItemDto> getItems(String userId) {
        return toDtos(getOrCreateWishlist(userId));
    }

    public List<WishlistItemDto> addItem(String userId, AddWishlistItemRequest req) {
        productService.getEntityById(req.getProductId());

        Wishlist wishlist = getOrCreateWishlist(userId);
        boolean alreadyPresent = wishlist.getItems().stream()
                .anyMatch(i -> i.getProductId().equals(req.getProductId()));

        if (!alreadyPresent) {
            WishlistItem item = new WishlistItem();
            item.setProductId(req.getProductId());
            item.setAddedAt(Instant.now());
            wishlist.getItems().add(item);
            wishlistRepository.save(wishlist);
        }

        return toDtos(wishlist);
    }

    public List<WishlistItemDto> removeItem(String userId, String productId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        wishlist.getItems().removeIf(i -> i.getProductId().equals(productId));
        wishlistRepository.save(wishlist);
        return toDtos(wishlist);
    }

    private List<WishlistItemDto> toDtos(Wishlist wishlist) {
        return wishlist.getItems().stream()
                .map(this::toDto)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    private Optional<WishlistItemDto> toDto(WishlistItem item) {
        return productRepository.findById(item.getProductId()).map(product -> {
            VariantOption firstVariant = product.getVariants().isEmpty() ? null : product.getVariants().get(0);
            double price = firstVariant != null ? firstVariant.getPrice() : 0;
            String variant = firstVariant != null ? firstVariant.getLabel() : "";
            String image = product.getImages().isEmpty() ? "" : product.getImages().get(0);
            String category = product.getCategoryId() == null ? null
                    : categoryRepository.findById(product.getCategoryId()).map(Category::getName).orElse(null);
            return new WishlistItemDto(
                    product.getId(), product.getName(), variant, category,
                    image, price, product.getStockCount(), item.getAddedAt()
            );
        });
    }

    private Wishlist getOrCreateWishlist(String userId) {
        return wishlistRepository.findByUserId(userId).orElseGet(() -> {
            Wishlist wishlist = new Wishlist();
            wishlist.setUserId(userId);
            return wishlistRepository.save(wishlist);
        });
    }
}
