package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CompanyInfo;
import com.example.livestreambackend.dto.Receipt;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.mail.EmailSender;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.model.PurchaseType;
import com.example.livestreambackend.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceiptServiceImpl implements ReceiptService {

    private final PurchaseRepository purchaseRepository;
    private final EmailSender emailSender;
    private final CompanyInfo company;

    public ReceiptServiceImpl(PurchaseRepository purchaseRepository,
                              EmailSender emailSender,
                              @Value("${company.name:[Virksomhedens navn]}") String companyName,
                              @Value("${company.cvr:[CVR-nummer]}") String companyCvr,
                              @Value("${company.address:[Adresse]}") String companyAddress,
                              @Value("${company.email:[Kontakt-e-mail]}") String companyEmail) {
        this.purchaseRepository = purchaseRepository;
        this.emailSender = emailSender;
        this.company = new CompanyInfo(companyName, companyCvr, companyAddress, companyEmail);
    }

    @Override
    @Transactional(readOnly = true)
    public Receipt createReceipt(Long purchaseId) {
        Purchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new NotFoundException("Purchase not found: " + purchaseId));
        if (!purchase.isPaid()) {
            throw new IllegalStateException("Only PAID purchases get a receipt, but status was " + purchase.getStatus());
        }

        boolean yearPass = purchase.getType() == PurchaseType.YEAR_PASS;
        String itemType = yearPass ? "Årspas" : "Video";
        String description = yearPass
                ? "Adgang til alle videoer fra " + purchase.getEvent().getTitle()
                : purchase.getVideo().getTitle() + " (" + purchase.getVideo().getEvent().getTitle() + ")";

        return new Receipt(
                purchase.getId(),
                purchase.getPaymentReference(),
                purchase.getPurchasedAt(),
                purchase.getAccount().getName(),
                purchase.getAccount().getEmail(),
                itemType,
                description,
                purchase.getAmount(),
                company);
    }

    /**
     * Runs in its own transaction, because it is called after the payment's transaction has committed.
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public void sendReceipt(Long purchaseId) {
        Receipt receipt = createReceipt(purchaseId);
        emailSender.send(receipt.customerEmail(), receipt.subject(), receipt.body());
    }
}
