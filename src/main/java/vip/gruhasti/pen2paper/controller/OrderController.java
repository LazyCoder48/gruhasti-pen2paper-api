package vip.gruhasti.pen2paper.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.gruhasti.pen2paper.dto.PlaceOrderRequest;
import vip.gruhasti.pen2paper.model.Order;
import vip.gruhasti.pen2paper.security.AuthenticatedUser;
import vip.gruhasti.pen2paper.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Order placeOrder(Authentication authentication, @Valid @RequestBody PlaceOrderRequest req) {
        AuthenticatedUser customer = authentication.getDetails() instanceof AuthenticatedUser au ? au : null;
        return orderService.placeOrder(authentication.getName(), req, customer);
    }

    @GetMapping
    public List<Order> listMine(Authentication authentication) {
        return orderService.listMine(authentication.getName());
    }

    @GetMapping("/{id}")
    public Order getMine(Authentication authentication, @PathVariable String id) {
        return orderService.getMine(authentication.getName(), id);
    }
}
