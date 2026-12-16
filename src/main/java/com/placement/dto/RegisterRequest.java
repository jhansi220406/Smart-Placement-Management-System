package com.placement.dto;
import com.placement.model.Role;
import jakarta.validation.constraints.*;
public record RegisterRequest(@NotBlank String fullName,@Email @NotBlank String email,
 @Size(min=8) String password,@NotNull Role role,String branch,
 @DecimalMin("0.0") @DecimalMax("10.0") Double cgpa,@Min(0) Integer activeBacklogs,Integer graduationYear) {}
