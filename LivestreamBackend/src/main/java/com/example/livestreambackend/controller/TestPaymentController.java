package com.example.livestreambackend.controller;

import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.model.PurchaseType;
import com.example.livestreambackend.service.PurchaseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

/**
 * The fake payment page used until a real payment provider (Stripe) is added.
 * <p>
 * The customer lands here after {@link CheckoutController} has created a PENDING purchase,
 * and can either "pay" (PENDING → PAID) or cancel (PENDING → CANCELLED).
 * With Stripe, this controller is replaced by Stripe's own checkout page and a webhook.
 */
@Controller
@RequestMapping("/test-payment")
public class TestPaymentController {

    private final PurchaseService purchaseService;

    public TestPaymentController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    /**
     * Shows the order summary. Only the owner of the purchase can see it.
     */
    @GetMapping("/{paymentReference}")
    public String showPaymentPage(@PathVariable String paymentReference, Principal principal, Model model) {
        model.addAttribute("purchase", purchaseService.getPendingPurchase(principal.getName(), paymentReference));
        return "test-payment";
    }

    /**
     * Simulates a successful payment and sends the customer straight to what they bought:
     * the player for a single video, "Mine køb" (with the active year passes) for a year pass.
     */
    @PostMapping("/{paymentReference}/pay")
    public String pay(@PathVariable String paymentReference, Principal principal) {
        // Ownership check first, so a logged-in user cannot pay or cancel someone else's purchase
        purchaseService.getPendingPurchase(principal.getName(), paymentReference);
        Purchase purchase = purchaseService.confirmPurchase(paymentReference);
        if (purchase.getType() == PurchaseType.SINGLE_VIDEO) {
            return "redirect:/videos/" + purchase.getVideo().getId() + "/watch?paid";
        }
        return "redirect:/my-purchases?paid";
    }

    /**
     * The customer regrets and cancels the payment.
     */
    @PostMapping("/{paymentReference}/cancel")
    public String cancel(@PathVariable String paymentReference, Principal principal) {
        purchaseService.getPendingPurchase(principal.getName(), paymentReference);
        purchaseService.cancelPurchase(paymentReference);
        return "redirect:/?cancelled";
    }
}
