package com.example.livestreambackend.dto;

import jakarta.validation.constraints.AssertTrue;

/**
 * Formularen på "Bekræft køb"-siden (user story #12).
 * Købet kan kun gennemføres, når kunden har markeret checkboxen.
 * Tjekket sker her på serveren, så det ikke kan omgås ved at fjerne
 * "required" i browseren eller sende en POST direkte.
 */
public class CheckoutForm {

    @AssertTrue(message = "Du skal acceptere, at fortrydelsesretten bortfalder, før du kan betale")
    private boolean acceptWithdrawalWaiver;

    public boolean isAcceptWithdrawalWaiver() {
        return acceptWithdrawalWaiver;
    }

    public void setAcceptWithdrawalWaiver(boolean acceptWithdrawalWaiver) {
        this.acceptWithdrawalWaiver = acceptWithdrawalWaiver;
    }
}
