package com.example.livestreambackend.controller;

import com.example.livestreambackend.exception.AlreadyPurchasedException;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.service.PurchaseService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;


    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping("/videos/{videoId}")
    public String buyVideo(@PathVariable Long videoId, Principal principal) {
        try {
            Purchase purchase = purchaseService.buyVideo(principal.getName(), videoId);
            return "redirect:/test-payment/" + purchase.getPaymentReference();
        } catch (AlreadyPurchasedException e) {
            return "redirect:/?alreadyPurchased";
        }
    }

    @PostMapping("/year-passes/{eventId}")
    public String buyYearPass(@PathVariable Long eventId, Principal principal) {
        try {
            Purchase purchase = purchaseService.buyYearPass(principal.getName(), eventId);
            return "redirect:/test-payment/" + purchase.getPaymentReference();
        } catch (AlreadyPurchasedException e) {
            return "redirect:/?alreadyPurchased";
        }
    }
}
