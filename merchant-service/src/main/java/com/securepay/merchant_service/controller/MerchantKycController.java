package com.securepay.merchant_service.controller;

import com.securepay.merchant_service.request.MerchantKycRequest;
import com.securepay.merchant_service.response.MerchantKycResponse;
import com.securepay.merchant_service.response.MerchantKycReviewResponse;
import com.securepay.merchant_service.service.MerchantKycService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/merchant-kyc")
@RequiredArgsConstructor
public class MerchantKycController {

    private final MerchantKycService merchantKycService;

    @PostMapping("/{merchantId}/submit")
    public ResponseEntity<MerchantKycResponse> submitKyc(
            @PathVariable String merchantId,
            @Valid @RequestBody MerchantKycRequest request) {

        MerchantKycResponse response =
                merchantKycService.submitKyc(merchantId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/{merchantId}/review")
    public ResponseEntity<MerchantKycReviewResponse> getKycForReview(
            @PathVariable String merchantId) {

        MerchantKycReviewResponse response =
                merchantKycService.getKycForReview(merchantId);

        return ResponseEntity.ok(response);
    }
}
