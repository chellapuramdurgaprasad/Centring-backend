package com.centring.master.dto.response;

import java.util.UUID;

public record MasterLoginPayload(
        long expiresIn,
        UUID userId,
        UUID organizationId,
        String organizationCode,
        String ownerName,
        String role
) {}