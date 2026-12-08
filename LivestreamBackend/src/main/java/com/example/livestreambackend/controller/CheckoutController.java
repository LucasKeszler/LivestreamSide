package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.CheckoutForm;
import com.example.livestreambackend.dto.CheckoutSummary;
import com.example.livestreambackend.exception.AlreadyPurchasedException;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.service.CheckoutService;
import com.example.livestreambackend.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.function.Supplier;

/**
 * "Bekræft køb" (wireframe 6, user story #12).
 * <p>
 * Kunden ser en ordreoversigt og skal markere, at fortrydelsesretten bortfalder,
 * før købet kan gennemføres. Uden markeringen bliver der ikke kaldt noget i PurchaseService.
 * <p>
 * This is the first step of the purchase flow:
 * checkout page (this) → PurchaseService creates a PENDING purchase → test payment page → PAID.
 * The purchase is only started when the checkbox is ticked, so the waiver is always accepted
 * before payment. With Stripe, the redirect goes to Stripe's checkout instead of /test-payment.
 * <p>
 * Requires login, because /checkout is not in the public pages in SecurityConfig.
 */
@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final PurchaseService purchaseService;

    public CheckoutController(CheckoutService checkoutService, PurchaseService purchaseService) {
        this.checkoutService = checkoutService;
        this.purchaseService = purchaseService;
    }

    // --- Enkeltvideo ---

    @GetMapping("/video/{videoId}")
    public String confirmVideo(@PathVariable Long videoId, Authentication authentication, Model model) {
        CheckoutSummary summary = checkoutService.getVideoSummary(videoId);
        boolean alreadyOwned = purchaseService.hasAccessToVideo(authentication.getName(), videoId);
        return showPage(model, summary, "/checkout/video/" + videoId, new CheckoutForm(), alreadyOwned);
    }

    @PostMapping("/video/{videoId}")
    public String buyVideo(@PathVariable Long videoId,
                           @Valid @ModelAttribute("form") CheckoutForm form,
                           BindingResult bindingResult,
                           Authentication authentication,
                           Model model) {
        return handlePurchase(form, bindingResult, model,
                () -> checkoutService.getVideoSummary(videoId),
                "/checkout/video/" + videoId,
                () -> purchaseService.buyVideo(authentication.getName(), videoId));
    }

    // --- Årspas ---

    @GetMapping("/year-pass/{eventId}")
    public String confirmYearPass(@PathVariable Long eventId, Model model) {
        CheckoutSummary summary = checkoutService.getYearPassSummary(eventId);
        return showPage(model, summary, "/checkout/year-pass/" + eventId, new CheckoutForm(), false);
    }

    @PostMapping("/year-pass/{eventId}")
    public String buyYearPass(@PathVariable Long eventId,
                              @Valid @ModelAttribute("form") CheckoutForm form,
                              BindingResult bindingResult,
                              Authentication authentication,
                              Model model) {
        return handlePurchase(form, bindingResult, model,
                () -> checkoutService.getYearPassSummary(eventId),
                "/checkout/year-pass/" + eventId,
                () -> purchaseService.buyYearPass(authentication.getName(), eventId));
    }

    // --- Errors ---

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound() {
        return "checkout/not-found";
    }

    // --- Fælles ---

    private String handlePurchase(CheckoutForm form, BindingResult bindingResult, Model model,
                                  Supplier<CheckoutSummary> summary, String actionUrl,
                                  Supplier<Purchase> startPurchase) {
        if (bindingResult.hasErrors()) {
            // Checkboxen er ikke markeret: vis siden igen med fejlen. Intet bliver købt.
            return showPage(model, summary.get(), actionUrl, form, false);
        }

        try {
            // Creates a PENDING purchase (or continues an unfinished one) and starts the payment
            Purchase started = startPurchase.get();
            return "redirect:/test-payment/" + started.getPaymentReference();
        } catch (AlreadyPurchasedException e) {
            return showPage(model, summary.get(), actionUrl, form, true);
        }
    }

    private String showPage(Model model, CheckoutSummary summary, String actionUrl,
                            CheckoutForm form, boolean alreadyOwned) {
        model.addAttribute("summary", summary);
        model.addAttribute("actionUrl", actionUrl);
        model.addAttribute("form", form);
        model.addAttribute("alreadyOwned", alreadyOwned);
        return "checkout/confirm";
    }
}
