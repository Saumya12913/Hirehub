package com.hirehub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Job title cannot be empty")
    private String title;

    @Column(length = 2000)
    private String description;

    @DecimalMin(value = "0", message = "Salary cannot be negative")
    private double salary;                      // annual CTC in INR

    private String location;
    private String jobType;                     // Full-Time | Part-Time | Contract | Internship
    private String workMode;                    // On-Site | Remote | Hybrid
    private String status = "Open";             // Open | Closed | Draft
    private String category;                    // IT | Finance | Healthcare, etc.
    private String requiredQualification;       // B.Tech | MBA | MCA, etc.

    @Min(value = 0, message = "Experience cannot be negative")
    private int    requiredExperience;          // years

    private String skills;                      // comma-separated required skills
    private String employerName;
    private String companyName;
    private String companyWebsite;
    private Long   employerId;
    private String postedDate;
    private String closingDate;
    private int    openings;
    private int    applicationsCount;
    private String priority;                    // High | Medium | Low
    private String remarks;
    private boolean isActive = true;

    // Business logic
    public void closeJob()          { this.status = "Closed"; this.isActive = false; }
    public void receiveApplication(){ this.applicationsCount++; }

    // Getters & Setters
    public Long   getId()                              { return id; }
    public void   setId(Long id)                       { this.id = id; }
    public String getTitle()                           { return title; }
    public void   setTitle(String t)                   { this.title = t; }
    public String getDescription()                     { return description; }
    public void   setDescription(String d)             { this.description = d; }
    public double getSalary()                          { return salary; }
    public void   setSalary(double s)                  { this.salary = s; }
    public String getLocation()                        { return location; }
    public void   setLocation(String l)                { this.location = l; }
    public String getJobType()                         { return jobType; }
    public void   setJobType(String t)                 { this.jobType = t; }
    public String getWorkMode()                        { return workMode; }
    public void   setWorkMode(String w)                { this.workMode = w; }
    public String getStatus()                          { return status; }
    public void   setStatus(String s)                  { this.status = s; }
    public String getCategory()                        { return category; }
    public void   setCategory(String c)                { this.category = c; }
    public String getRequiredQualification()           { return requiredQualification; }
    public void   setRequiredQualification(String q)   { this.requiredQualification = q; }
    public int    getRequiredExperience()              { return requiredExperience; }
    public void   setRequiredExperience(int e)         { this.requiredExperience = e; }
    public String getSkills()                          { return skills; }
    public void   setSkills(String s)                  { this.skills = s; }
    public String getEmployerName()                    { return employerName; }
    public void   setEmployerName(String e)            { this.employerName = e; }
    public String getCompanyName()                     { return companyName; }
    public void   setCompanyName(String c)             { this.companyName = c; }
    public String getCompanyWebsite()                  { return companyWebsite; }
    public void   setCompanyWebsite(String w)          { this.companyWebsite = w; }
    public Long   getEmployerId()                      { return employerId; }
    public void   setEmployerId(Long e)                { this.employerId = e; }
    public String getPostedDate()                      { return postedDate; }
    public void   setPostedDate(String d)              { this.postedDate = d; }
    public String getClosingDate()                     { return closingDate; }
    public void   setClosingDate(String d)             { this.closingDate = d; }
    public int    getOpenings()                        { return openings; }
    public void   setOpenings(int o)                   { this.openings = o; }
    public int    getApplicationsCount()               { return applicationsCount; }
    public void   setApplicationsCount(int a)          { this.applicationsCount = a; }
    public String getPriority()                        { return priority; }
    public void   setPriority(String p)                { this.priority = p; }
    public String getRemarks()                         { return remarks; }
    public void   setRemarks(String r)                 { this.remarks = r; }
    public boolean isActive()                          { return isActive; }
    public void   setActive(boolean a)                 { this.isActive = a; }
}
