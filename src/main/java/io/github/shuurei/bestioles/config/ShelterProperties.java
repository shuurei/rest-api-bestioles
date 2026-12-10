package io.github.shuurei.bestioles.config;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("bestioles.shelter")
public record ShelterProperties (
    @NotBlank String name,
    @Min(1) @Max(50) int maxCapacity,
    @NotBlank @Email String contactEmail
) {}
