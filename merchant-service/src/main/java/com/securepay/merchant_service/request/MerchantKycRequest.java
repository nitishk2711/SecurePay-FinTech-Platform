package com.securepay.merchant_service.request;

import com.securepay.merchant_service.enums.BusinessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MerchantKycRequest {

    @NotNull(message = "Business type is required")
    private BusinessType businessType;

    @Pattern(
            regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$",
            message = "Invalid PAN format"
    )
    private String panNumber;

    @Pattern(
            regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$",
            message = "Invalid GST number format"
    )
    private String gstNumber;

    @NotBlank(message = "Registered address is required")
    @Size(max = 1000)
    private String registeredAddress;
}
