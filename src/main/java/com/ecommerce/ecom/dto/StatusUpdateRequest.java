package com.ecommerce.ecom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest (
        @NotBlank @Size(min = 3, max = 20 ) String status
){}


