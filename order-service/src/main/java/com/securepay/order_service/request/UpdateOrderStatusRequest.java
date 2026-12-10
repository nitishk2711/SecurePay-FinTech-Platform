package com.securepay.order_service.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderStatusRequest {

    @NotBlank(message = "Status is required")
    private String status;

    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;
}
