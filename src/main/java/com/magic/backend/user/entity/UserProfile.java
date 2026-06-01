package com.magic.backend.user.entity;

import com.magic.backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile extends AuditEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @NotBlank(message = "Display name is required")
    @Size(max = 100, message = "Display name must be less than 100 characters")
    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Size(max = 512, message = "Avatar URL must be less than 512 characters")
    @Column(name = "avatar_url")
    private String avatarUrl;

    @Size(max = 50, message = "Pronouns must be less than 50 characters")
    private String pronouns;

    private LocalDate birthday;

    @Size(max = 30, message = "Phone number must be less than 30 characters")
    @Column(name = "phone_number")
    private String phoneNumber;
}
