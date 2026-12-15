
package com.centring.master.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "master_user_roles")
@IdClass(MasterUserRole.MasterUserRoleId.class)
public class MasterUserRole {

    @Id
    @JdbcTypeCode(org.hibernate.type.SqlTypes.BINARY)
    @Column(name = "user_id", columnDefinition = "BINARY(16)")
    private UUID userId;

    @Id
    @Column(name = "role_id")
    private Long roleId;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private LocalDateTime assignedAt;

    public MasterUserRole() {
    }

    @PrePersist
    public void setAssignedAt() {
        if (assignedAt == null) {
            assignedAt = LocalDateTime.now();
        }
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public static class MasterUserRoleId implements Serializable {

        private UUID userId;
        private Long roleId;

        public MasterUserRoleId() {
        }

        public MasterUserRoleId(UUID userId, Long roleId) {
            this.userId = userId;
            this.roleId = roleId;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) return true;
            if (!(object instanceof MasterUserRoleId)) return false;
            MasterUserRoleId that = (MasterUserRoleId) object;
            return Objects.equals(userId, that.userId)
                    && Objects.equals(roleId, that.roleId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(userId, roleId);
        }
    }
}
