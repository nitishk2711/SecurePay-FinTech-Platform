package com.securepay.merchant_service.request;

import com.securepay.merchant_service.enums.KycDocumentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
@Data
public class MerchantKycSubmissionRequest {
    @NotNull(message = "KYC details are required")
    @Valid
    private MerchantKycRequest kycDetails;

    @NotEmpty(message = "At least one document type is required")
    @Size(max = 10, message = "Maximum 10 documents are allowed")
    private List<@NotNull(message = "Document type cannot be null") KycDocumentType> documentTypes;
}
