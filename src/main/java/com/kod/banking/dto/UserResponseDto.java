package com.kod.banking.dto;

public class UserResponseDto {
    private Long uid;
    private String username;
    private String email;
    private Double balance;
    private String phone;
    private String role;

    // Constructors
    public UserResponseDto() {}

    public UserResponseDto(Long uid, String username, String email, Double balance, String phone, String role) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.balance = balance;
        this.phone = phone;
        this.role = role;
    }

    // Getters and Setters
    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}