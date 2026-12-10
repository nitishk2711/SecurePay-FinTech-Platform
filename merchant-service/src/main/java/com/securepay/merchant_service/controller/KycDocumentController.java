package com.securepay.merchant_service.controller;

import com.securepay.merchant_service.request.KycDocumentRequest;
import com.securepay.merchant_service.response.KycDocumentResponse;
import com.securepay.merchant_service.service.KycDocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

    @RestController
    @RequestMapping("/api/merchant-kyc")
    @RequiredArgsConstructor
    public class KycDocumentController {

        private final KycDocumentService kycDocumentService;
        @Operation(
                requestBody = @RequestBody(
                        content = @Content(
                                mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                                encoding = @Encoding(
                                        name = "request",
                                        contentType = MediaType.APPLICATION_JSON_VALUE
                                )
                        )
                )
        )
        @PostMapping(
                value = "/{merchantId}/documents",
                consumes = MediaType.MULTIPART_FORM_DATA_VALUE
        )
        public ResponseEntity<KycDocumentResponse> uploadDocument(
                @PathVariable String merchantId,
                @Valid @RequestPart("request") KycDocumentRequest request,
                @RequestPart("file") MultipartFile file) {

            KycDocumentResponse response =
                    kycDocumentService.uploadDocument(merchantId, request, file);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
}
