package com.trendy.common.domain.user;

import com.trendy.common.domain.common.BaseEntity;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("users")
public class User extends BaseEntity {
    
    @Column("email")
    private String email;
    
    @Column("password")
    private String password;
    
    @Column("name")
    private String name;
    
    @Column("role")
    private UserRole role;
    
    @Column("last_login_at")
    private LocalDateTime lastLoginAt;
    
    @Column("is_active")
    private Boolean isActive;
    
    protected User() {
        super();
    }
    
    public User(String email, String password, String name, UserRole role) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.role = role;
        this.isActive = true;
    }
    
    // Business methods
    public void updateLastLoginAt() {
        this.lastLoginAt = LocalDateTime.now();
    }
    
    public void deactivate() {
        this.isActive = false;
    }
    
    public void activate() {
        this.isActive = true;
    }
    
    public void changePassword(String newPassword) {
        this.password = newPassword;
    }
    
    public boolean isAdmin() {
        return UserRole.ADMIN.equals(this.role);
    }
    
    // Getters
    public String getEmail() {
        return email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public String getName() {
        return name;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
}
