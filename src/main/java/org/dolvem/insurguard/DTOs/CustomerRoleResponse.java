package org.dolvem.insurguard.DTOs;

import org.dolvem.insurguard.Entity.RoleName;

import java.util.UUID;

public record CustomerRoleResponse(
        UUID roleId,
        RoleName roleName

) {
}
