package com.hirehub.entity;

import jakarta.persistence.*;

@MappedSuperclass
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    protected String name;

    @Column(unique = true)
    protected String email;

    protected String password;
    protected String phone;
    protected String role;
    protected String address;
    protected boolean isActive = true;
    protected String createdDate;
    protected String lastLogin;
    protected int    loginCount = 0;
    protected String accountStatus;
    protected String remarks;

    // Getters & Setters
    public Long   getId()                        { return id; }
    public void   setId(Long id)                 { this.id = id; }
    public String getName()                      { return name; }
    public void   setName(String name)           { this.name = name; }
    public String getEmail()                     { return email; }
    public void   setEmail(String email)         { this.email = email; }
    public String getPassword()                  { return password; }
    public void   setPassword(String password)   { this.password = password; }
    public String getPhone()                     { return phone; }
    public void   setPhone(String phone)         { this.phone = phone; }
    public String getRole()                      { return role; }
    public void   setRole(String role)           { this.role = role; }
    public String getAddress()                   { return address; }
    public void   setAddress(String address)     { this.address = address; }
    public boolean isActive()                    { return isActive; }
    public void   setActive(boolean active)      { this.isActive = active; }
    public String getCreatedDate()               { return createdDate; }
    public void   setCreatedDate(String d)       { this.createdDate = d; }
    public String getLastLogin()                 { return lastLogin; }
    public void   setLastLogin(String l)         { this.lastLogin = l; }
    public int    getLoginCount()                { return loginCount; }
    public void   setLoginCount(int c)           { this.loginCount = c; }
    public String getAccountStatus()             { return accountStatus; }
    public void   setAccountStatus(String s)     { this.accountStatus = s; }
    public String getRemarks()                   { return remarks; }
    public void   setRemarks(String r)           { this.remarks = r; }
}
