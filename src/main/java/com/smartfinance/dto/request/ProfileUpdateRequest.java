package com.smartfinance.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

/** Request DTO for editing user profile */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ProfileUpdateRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Size(max = 20)
    private String phone;

    @Size(max = 10)
    private String currency;
}
