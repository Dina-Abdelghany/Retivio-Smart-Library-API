package com.retivio.library.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateBorrowRecordRequest(
        @NotBlank String userId,
        @NotBlank String isbn,
        @Min(1) @Max(5) Integer rating,
        String status
) {
}
