package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.MyPurchasesService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * "Mine køb": aktive årspas og alle køb for den indloggede kunde (user story #14, wireframe 7).
 * Siden kræver login, fordi den ikke står på listen over offentlige sider i SecurityConfig.
 * Kunden ser altid kun sine egne køb: e-mailen kommer fra login, ikke fra URL'en.
 */
@Controller
public class MyPurchasesController {

    private final MyPurchasesService myPurchasesService;

    public MyPurchasesController(MyPurchasesService myPurchasesService) {
        this.myPurchasesService = myPurchasesService;
    }

    @GetMapping("/my-purchases")
    public String showMyPurchases(Authentication authentication, Model model) {
        model.addAttribute("overview", myPurchasesService.getOverview(authentication.getName()));
        return "my-purchases";
    }
}
