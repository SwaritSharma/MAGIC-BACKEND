package com.magic.backend.relationship.dto;

import com.magic.backend.relationship.entity.BucketListStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BucketListItemRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;

    private String description;

    @Builder.Default
    private BucketListStatus status = BucketListStatus.PENDING;

    private OffsetDateTime targetDate;
}
