package com.magic.backend.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProfileRequest {

    @NotBlank(message = "Display name is required")
    @Size(max = 100, message = "Display name must be less than 100 characters")
    private String displayName;

    @Size(max = 512, message = "Avatar URL must be less than 512 characters")
    private String avatarUrl;

    @Size(max = 50, message = "Pronouns must be less than 50 characters")
    private String pronouns;

    private LocalDate birthday;

    @Size(max = 30, message = "Phone number must be less than 30 characters")
    private String phoneNumber;
}
