package org.gym.dto;

public record CreatedProfileResponseDto<T>(
        T profile,
        String generatedPassword
) {}