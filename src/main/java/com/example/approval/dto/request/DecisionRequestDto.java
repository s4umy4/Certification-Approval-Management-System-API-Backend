package com.example.approval.dto.request;

import jakarta.validation.constraints.Size;

/** Body for verify / reject. Remarks are optional for verify and mandatory for reject. */
public record DecisionRequestDto(@Size(max = 500) String remarks) {
}
