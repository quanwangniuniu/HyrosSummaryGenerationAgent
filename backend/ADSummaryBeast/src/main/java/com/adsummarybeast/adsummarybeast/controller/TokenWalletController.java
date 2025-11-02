package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.TokenWallet;
import com.adsummarybeast.adsummarybeast.model.TokenTransaction;
import com.adsummarybeast.adsummarybeast.service.TokenWalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "*")
public class TokenWalletController {

    @Autowired
    private TokenWalletService walletService;

    @GetMapping("/balance/{walletId}")
    public ResponseEntity<?> getBalance(@PathVariable Long walletId) {
        try {
            BigDecimal balance = walletService.getBalance(walletId);
            Map<String, Object> response = new HashMap<>();
            response.put("walletId", walletId);
            response.put("balance", balance);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/user/{userId}/org/{organizationId}")
    public ResponseEntity<?> getOrCreateWallet(
            @PathVariable Long userId,
            @PathVariable Long organizationId) {
        try {
            TokenWallet wallet = walletService.createOrGetWallet(userId, organizationId);
            return ResponseEntity.ok(wallet);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/transactions/{walletId}")
    public ResponseEntity<?> getTransactions(
            @PathVariable Long walletId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<TokenTransaction> transactions = walletService.getTransactionHistory(walletId, page, size);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/consume")
    public ResponseEntity<?> consumeTokens(@RequestBody Map<String, Object> request) {
        try {
            Long walletId = Long.parseLong(request.get("walletId").toString());
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String reason = request.get("reason").toString();
            String referenceId = request.get("referenceId").toString();

            boolean success = walletService.consumeTokens(walletId, amount, reason, referenceId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            if (!success) {
                response.put("message", "Insufficient balance");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
