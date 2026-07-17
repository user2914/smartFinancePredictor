package com.smartfinance.dto.response;

import lombok.*;
import java.util.List;

/** Response DTO for successful JWT login */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class JwtResponse {

    private String token;

    @Builder.Default
    private String type = "Bearer";

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String currency;
    private List<String> roles;
}
