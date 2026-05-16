package com.rvneto.broker.identity.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "walletClient", url = "${app.services.wallet-url}")
public interface WalletClient {

    @PostMapping("/api/v1/wallets/{userId}/deposit")
    void createAccount(@PathVariable String userId,
                       @RequestParam BigDecimal amount);
}
