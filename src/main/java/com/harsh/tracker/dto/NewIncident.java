package com.harsh.tracker.dto;

import com.harsh.tracker.model.Severity;
import jakarta.validation.constraints.*;

public record NewIncident(@NotBlank @Size(max = 200) String title, @NotNull Severity severity,
                          @Positive int assetId, @Positive int assignedTo) {}
