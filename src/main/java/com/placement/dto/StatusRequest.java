package com.placement.dto;
import com.placement.model.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
public record StatusRequest(@NotNull ApplicationStatus status) {}
