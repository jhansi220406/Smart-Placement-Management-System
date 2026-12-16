package com.placement.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record JobRequest(@NotBlank String title,@NotNull Long companyId,
 @NotNull @DecimalMin("0.0") @DecimalMax("10.0") Double minimumCgpa,
 @NotNull @Min(0) Integer maximumBacklogs,@NotBlank String eligibleBranches,
 @NotNull Integer graduationYear,LocalDate applicationDeadline,String description) {}
