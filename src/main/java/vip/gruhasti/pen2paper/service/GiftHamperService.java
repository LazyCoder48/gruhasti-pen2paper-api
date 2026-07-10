package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.CreateGiftHamperRequest;
import vip.gruhasti.pen2paper.dto.GiftHamperEligibleItemDto;
import vip.gruhasti.pen2paper.dto.GiftHamperSelection;
import vip.gruhasti.pen2paper.dto.GiftHamperSummaryDto;
import vip.gruhasti.pen2paper.model.CartItem;
import vip.gruhasti.pen2paper.model.GiftHamper;
import vip.gruhasti.pen2paper.model.GiftHamperItem;
import vip.gruhasti.pen2paper.model.Product;
import vip.gruhasti.pen2paper.model.VariantOption;
import vip.gruhasti.pen2paper.repository.GiftHamperRepository;
import vip.gruhasti.pen2paper.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GiftHamperService {

    private static final int MIN_ITEMS = 2;

    private final ProductRepository productRepository;
    private final GiftHamperRepository giftHamperRepository;
    private final CartService cartService;

    public List<GiftHamperEligibleItemDto> listEligibleItems() {
        return productRepository.findAll().stream()
                .flatMap(p -> p.getVariants().stream()
                        .filter(VariantOption::isGiftHamperEligible)
                        .map(v -> new GiftHamperEligibleItemDto(
                                p.getId(), p.getName(), v.getLabel(), v.getPrice(),
                                p.getImages().isEmpty() ? "" : p.getImages().get(0), v.getStock()
                        )))
                .toList();
    }

    public GiftHamper createHamper(String userId, CreateGiftHamperRequest req) {
        if (req.getItems().size() < MIN_ITEMS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A gift hamper needs at least " + MIN_ITEMS + " items");
        }

        record Resolved(Product product, VariantOption variant) {}

        List<Resolved> resolved = new ArrayList<>();
        for (GiftHamperSelection selection : req.getItems()) {
            Product product = productRepository.findById(selection.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
            VariantOption variant = product.getVariants().stream()
                    .filter(v -> v.getLabel().equals(selection.getVariant()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown variant"));
            if (!variant.isGiftHamperEligible()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        product.getName() + " (" + variant.getLabel() + ") is not eligible for a gift hamper");
            }
            resolved.add(new Resolved(product, variant));
        }

        Resolved scarcest = resolved.stream()
                .min((a, b) -> Integer.compare(a.variant().getStock(), b.variant().getStock()))
                .orElseThrow();
        int availableQuantity = scarcest.variant().getStock();

        if (req.getQuantity() > availableQuantity) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only " + availableQuantity + " of this hamper combination available — limited by "
                            + scarcest.product().getName() + " (" + scarcest.variant().getLabel() + ")");
        }

        List<GiftHamperItem> hamperItems = resolved.stream()
                .map(r -> new GiftHamperItem(r.product().getId(), r.product().getName(), r.variant().getLabel(), r.variant().getPrice()))
                .toList();
        double totalPrice = hamperItems.stream().mapToDouble(GiftHamperItem::getPrice).sum() * req.getQuantity();

        GiftHamper hamper = new GiftHamper();
        hamper.setUserId(userId);
        hamper.setItems(hamperItems);
        hamper.setQuantity(req.getQuantity());
        hamper.setTotalPrice(totalPrice);
        hamper.setCreatedBy(userId);
        GiftHamper saved = giftHamperRepository.save(hamper);

        String image = resolved.get(0).product().getImages().isEmpty() ? "" : resolved.get(0).product().getImages().get(0);
        cartService.addHamperItem(userId, saved.getId(), hamperItems, req.getQuantity(), image);

        return saved;
    }

    public List<GiftHamperSummaryDto> listMine(String userId) {
        List<GiftHamper> hampers = giftHamperRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (hampers.isEmpty()) {
            return List.of();
        }

        Map<String, Integer> cartQtyByHamperId = cartService.getItems(userId).stream()
                .filter(ci -> ci.getId().startsWith("hamper__"))
                .collect(Collectors.toMap(ci -> ci.getId().substring("hamper__".length()), CartItem::getQty));

        return hampers.stream()
                .map(hamper -> new GiftHamperSummaryDto(
                        hamper.getId(), hamper.getItems(), hamper.getQuantity(),
                        cartQtyByHamperId.getOrDefault(hamper.getId(), 0), hamper.getTotalPrice(), hamper.getCreatedAt()
                ))
                .toList();
    }

    public long count() {
        return giftHamperRepository.count();
    }
}
