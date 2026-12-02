package com.tcyao.OrderingSystem.identity.dto;

import java.util.UUID;

public record CreateUserResponse(
        UUID id,
        String email
) {
}
