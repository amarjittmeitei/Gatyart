package com.yawolart.gatyart_api_management_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameOrganizationRequest(@NotBlank @Size(max = 150) String name) {
}
