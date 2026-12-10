package com.securepay.merchant_service.controller;

import com.securepay.merchant_service.request.MerchantKycSubmissionRequest;
import com.securepay.merchant_service.response.MerchantKycResponse;
import com.securepay.merchant_service.service.MerchantKycService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/merchant-kyc")
@RequiredArgsConstructor
public class MerchantKycSubmissionController {
    private final MerchantKycService merchantKycService;

    @PostMapping(
            value = "/{merchantId}/submit/all",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<MerchantKycResponse> submitKycWithDocuments(
            @PathVariable String merchantId,
            @Valid @RequestPart("request") MerchantKycSubmissionRequest request,
            @RequestPart("files") List<MultipartFile> files) {

        MerchantKycResponse response =
                merchantKycService.submitKycWithDocuments(
                        merchantId,
                        request,
                        files
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
