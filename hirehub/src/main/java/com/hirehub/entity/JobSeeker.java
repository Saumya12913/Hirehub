package com.hirehub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "job_seekers")
public class JobSeeker extends User {

    @Min(value = 0, message = "Experience years cannot be negative")
    private int experienceYears;

    private String qualification;      // e.g. B.Tech, MBA, MCA
    private String skills;             // comma-separated
    private String resumeUrl;
    private String portfolioLink;
    private String currentDesignation;
    private String currentCompany;

    @DecimalMin(value = "0", message = "Expected salary cannot be negative")
    private double expectedSalary;

    private String preferredLocation;
    private String availabilityStatus = "Actively Looking"; // Actively Looking | Open | Not Looking
    private double rating;
    private int    reviewsCount;
    private int    applicationsCount;
    private String certifications;
    private String languages;

    // Business logic
    public void applyForJob() { this.applicationsCount++; }

    // Getters & Setters
    public int    getExperienceYears()                  { return experienceYears; }
    public void   setExperienceYears(int y)             { this.experienceYears = y; }
    public String getQualification()                    { return qualification; }
    public void   setQualification(String q)            { this.qualification = q; }
    public String getSkills()                           { return skills; }
    public void   setSkills(String s)                   { this.skills = s; }
    public String getResumeUrl()                        { return resumeUrl; }
    public void   setResumeUrl(String r)                { this.resumeUrl = r; }
    public String getPortfolioLink()                    { return portfolioLink; }
    public void   setPortfolioLink(String p)            { this.portfolioLink = p; }
    public String getCurrentDesignation()               { return currentDesignation; }
    public void   setCurrentDesignation(String d)       { this.currentDesignation = d; }
    public String getCurrentCompany()                   { return currentCompany; }
    public void   setCurrentCompany(String c)           { this.currentCompany = c; }
    public double getExpectedSalary()                   { return expectedSalary; }
    public void   setExpectedSalary(double s)           { this.expectedSalary = s; }
    public String getPreferredLocation()                { return preferredLocation; }
    public void   setPreferredLocation(String l)        { this.preferredLocation = l; }
    public String getAvailabilityStatus()               { return availabilityStatus; }
    public void   setAvailabilityStatus(String s)       { this.availabilityStatus = s; }
    public double getRating()                           { return rating; }
    public void   setRating(double r)                   { this.rating = r; }
    public int    getReviewsCount()                     { return reviewsCount; }
    public void   setReviewsCount(int r)                { this.reviewsCount = r; }
    public int    getApplicationsCount()                { return applicationsCount; }
    public void   setApplicationsCount(int a)           { this.applicationsCount = a; }
    public String getCertifications()                   { return certifications; }
    public void   setCertifications(String c)           { this.certifications = c; }
    public String getLanguages()                        { return languages; }
    public void   setLanguages(String l)                { this.languages = l; }
}
