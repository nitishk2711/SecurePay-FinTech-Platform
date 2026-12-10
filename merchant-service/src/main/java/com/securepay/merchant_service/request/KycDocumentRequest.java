package com.securepay.merchant_service.request;

import com.securepay.merchant_service.enums.KycDocumentType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KycDocumentRequest {
    @NotNull(message = "Document type is required")
    private KycDocumentType documentType;
}
