package com.magic.backend.user.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponse {
    private UUID userId;
    private String displayName;
    private String avatarUrl;
    private String pronouns;
    private LocalDate birthday;
    private String phoneNumber;
}
