package vip.gruhasti.pen2paper.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.gruhasti.pen2paper.dto.CreateGiftHamperRequest;
import vip.gruhasti.pen2paper.dto.GiftHamperEligibleItemDto;
import vip.gruhasti.pen2paper.dto.GiftHamperSummaryDto;
import vip.gruhasti.pen2paper.model.GiftHamper;
import vip.gruhasti.pen2paper.service.GiftHamperService;

import java.util.List;

@RestController
@RequestMapping("/api/gift-hampers")
@RequiredArgsConstructor
public class GiftHamperController {

    private final GiftHamperService giftHamperService;

    @GetMapping("/eligible-items")
    public List<GiftHamperEligibleItemDto> eligibleItems() {
        return giftHamperService.listEligibleItems();
    }

    @PostMapping
    public GiftHamper create(Authentication authentication, @Valid @RequestBody CreateGiftHamperRequest req) {
        return giftHamperService.createHamper(authentication.getName(), req);
    }

    @GetMapping
    public List<GiftHamperSummaryDto> listMine(Authentication authentication) {
        return giftHamperService.listMine(authentication.getName());
    }
}
