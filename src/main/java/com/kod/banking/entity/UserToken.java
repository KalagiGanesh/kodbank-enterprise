package com.kod.banking.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_token")
public class UserToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tid")
    private Long tid;

    @Column(name = "token", nullable = false)
    private String token;

    @Column(name = "uid", nullable = false)
    private Long uid;

    @Column(name = "expiry", nullable = false)
    private LocalDateTime expiry;

    // Constructors
    public UserToken() {}

    public UserToken(String token, Long uid, LocalDateTime expiry) {
        this.token = token;
        this.uid = uid;
        this.expiry = expiry;
    }

    // Getters and Setters
    public Long getTid() {
        return tid;
    }

    public void setTid(Long tid) {
        this.tid = tid;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public LocalDateTime getExpiry() {
        return expiry;
    }

    public void setExpiry(LocalDateTime expiry) {
        this.expiry = expiry;
    }
}