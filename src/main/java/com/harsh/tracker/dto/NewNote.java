package com.harsh.tracker.dto;

import jakarta.validation.constraints.*;

public record NewNote(@NotBlank @Size(max = 2000) String note) {}
