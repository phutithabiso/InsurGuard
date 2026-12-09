package org.dolvem.insurguard.DTOs.Response;

import org.dolvem.insurguard.Entity.Enums.RoleName;

import java.util.UUID;

public record CustomerRoleResponse(
        UUID roleId,
        RoleName roleName

) {
}
