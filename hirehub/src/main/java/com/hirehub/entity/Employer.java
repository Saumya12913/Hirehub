package com.hirehub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "employers")
public class Employer extends User {

    @NotBlank(message = "Company name cannot be empty")
    private String companyName;

    private String companyType;       // IT, Finance, Healthcare, etc.
    private String website;
    private String designation;       // HR Manager, Recruiter, etc.
    private String gstNumber;
    private int    totalJobsPosted;
    private int    totalHires;
    private String preferredPaymentMode;
    private boolean verifiedEmployer = true;
    private String employerRating;
    private String supportEmail;
    private String supportPhone;
    private String country;
    private String timezone;
    private String subscriptionPlan = "Basic";
    private String feedbackNotes;

    // Business logic
    public void postJob()  { this.totalJobsPosted++; }
    public void hireCandidate() { this.totalHires++; }

    // Getters & Setters
    public String getCompanyName()                         { return companyName; }
    public void   setCompanyName(String c)                 { this.companyName = c; }
    public String getCompanyType()                         { return companyType; }
    public void   setCompanyType(String c)                 { this.companyType = c; }
    public String getWebsite()                             { return website; }
    public void   setWebsite(String w)                     { this.website = w; }
    public String getDesignation()                         { return designation; }
    public void   setDesignation(String d)                 { this.designation = d; }
    public String getGstNumber()                           { return gstNumber; }
    public void   setGstNumber(String g)                   { this.gstNumber = g; }
    public int    getTotalJobsPosted()                     { return totalJobsPosted; }
    public void   setTotalJobsPosted(int n)                { this.totalJobsPosted = n; }
    public int    getTotalHires()                          { return totalHires; }
    public void   setTotalHires(int n)                     { this.totalHires = n; }
    public String getPreferredPaymentMode()                { return preferredPaymentMode; }
    public void   setPreferredPaymentMode(String m)        { this.preferredPaymentMode = m; }
    public boolean isVerifiedEmployer()                    { return verifiedEmployer; }
    public void   setVerifiedEmployer(boolean v)           { this.verifiedEmployer = v; }
    public String getEmployerRating()                      { return employerRating; }
    public void   setEmployerRating(String r)              { this.employerRating = r; }
    public String getSupportEmail()                        { return supportEmail; }
    public void   setSupportEmail(String e)                { this.supportEmail = e; }
    public String getSupportPhone()                        { return supportPhone; }
    public void   setSupportPhone(String p)                { this.supportPhone = p; }
    public String getCountry()                             { return country; }
    public void   setCountry(String c)                     { this.country = c; }
    public String getTimezone()                            { return timezone; }
    public void   setTimezone(String t)                    { this.timezone = t; }
    public String getSubscriptionPlan()                    { return subscriptionPlan; }
    public void   setSubscriptionPlan(String s)            { this.subscriptionPlan = s; }
    public String getFeedbackNotes()                       { return feedbackNotes; }
    public void   setFeedbackNotes(String f)               { this.feedbackNotes = f; }
}
