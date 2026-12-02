package com.tcyao.OrderingSystem.identity.dto;

import jakarta.validation.constraints.Email;

public record LoginUserRequest(
        @Email String email,
        String password
) {
}
