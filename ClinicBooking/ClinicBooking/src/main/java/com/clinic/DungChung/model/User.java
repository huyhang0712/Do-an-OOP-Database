package com.clinic.DungChung.model;

/**
 * Model ánh xạ bảng USER.
 */
public class User {

    /** Cột user_id */
    private int userId;
    /** Cột full_name */
    private String fullName;
    /** Cột email */
    private String email;
    /** Cột password */
    private String password;
    /** Cột phone */
    private String phone;
    /** Cột role */
    private Role role;
    /** Cột is_active */
    private boolean active;

    public User() {
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", fullName='" + fullName + "'" +
                ", email='" + email + "'" +
                ", phone='" + phone + "'" +
                ", role=" + role +
                ", active=" + active +
                "}";
    }

}
