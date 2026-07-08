package com.hirehub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "offer_letters")
public class OfferLetter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long   applicationId;
    private Long   jobId;
    private Long   seekerId;
    private Long   employerId;
    private String seekerName;
    private String employerName;
    private String companyName;
    private String jobTitle;

    @DecimalMin(value = "0.01", message = "Salary must be positive")
    private double offeredSalary;        // annual CTC in INR

    private double taxAmount;            // TDS / 10%
    private double netSalary;
    private String offerDate;
    private String joiningDate;
    private boolean isAccepted;
    private String offerStatus = "Pending"; // Pending | Accepted | Rejected | Expired
    private String remarks;
    private String currency = "INR";
    private String offerType = "Standard"; // Standard | Revised | Conditional
    private String issuedBy;

    @PrePersist
    public void calculateTax() {
        this.taxAmount = this.offeredSalary * 0.10;
        this.netSalary = this.offeredSalary - this.taxAmount;
    }

    public void accept() { this.isAccepted = true; this.offerStatus = "Accepted"; }
    public void reject() { this.isAccepted = false; this.offerStatus = "Rejected"; }

    // Getters & Setters
    public Long   getId()                              { return id; }
    public void   setId(Long id)                       { this.id = id; }
    public Long   getApplicationId()                   { return applicationId; }
    public void   setApplicationId(Long a)             { this.applicationId = a; }
    public Long   getJobId()                           { return jobId; }
    public void   setJobId(Long j)                     { this.jobId = j; }
    public Long   getSeekerId()                        { return seekerId; }
    public void   setSeekerId(Long s)                  { this.seekerId = s; }
    public Long   getEmployerId()                      { return employerId; }
    public void   setEmployerId(Long e)                { this.employerId = e; }
    public String getSeekerName()                      { return seekerName; }
    public void   setSeekerName(String s)              { this.seekerName = s; }
    public String getEmployerName()                    { return employerName; }
    public void   setEmployerName(String e)            { this.employerName = e; }
    public String getCompanyName()                     { return companyName; }
    public void   setCompanyName(String c)             { this.companyName = c; }
    public String getJobTitle()                        { return jobTitle; }
    public void   setJobTitle(String t)                { this.jobTitle = t; }
    public double getOfferedSalary()                   { return offeredSalary; }
    public void   setOfferedSalary(double s)           { this.offeredSalary = s; }
    public double getTaxAmount()                       { return taxAmount; }
    public void   setTaxAmount(double t)               { this.taxAmount = t; }
    public double getNetSalary()                       { return netSalary; }
    public void   setNetSalary(double n)               { this.netSalary = n; }
    public String getOfferDate()                       { return offerDate; }
    public void   setOfferDate(String d)               { this.offerDate = d; }
    public String getJoiningDate()                     { return joiningDate; }
    public void   setJoiningDate(String d)             { this.joiningDate = d; }
    public boolean isAccepted()                        { return isAccepted; }
    public void   setAccepted(boolean a)               { this.isAccepted = a; }
    public String getOfferStatus()                     { return offerStatus; }
    public void   setOfferStatus(String s)             { this.offerStatus = s; }
    public String getRemarks()                         { return remarks; }
    public void   setRemarks(String r)                 { this.remarks = r; }
    public String getCurrency()                        { return currency; }
    public void   setCurrency(String c)                { this.currency = c; }
    public String getOfferType()                       { return offerType; }
    public void   setOfferType(String t)               { this.offerType = t; }
    public String getIssuedBy()                        { return issuedBy; }
    public void   setIssuedBy(String i)                { this.issuedBy = i; }
}
