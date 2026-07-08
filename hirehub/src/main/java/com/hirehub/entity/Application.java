package com.hirehub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jobTitle;
    private String companyName;
    private String seekerName;
    private String seekerEmail;
    private Long   jobId;
    private Long   seekerId;
    private Long   employerId;

    private String appliedDate;
    private String status = "Applied";    // Applied | Shortlisted | Interview | Rejected | Hired
    private boolean employerApproved;
    private String remarks;

    @Column(length = 2000)
    private String coverLetter;

    private String resumeUrl;
    private String expectedSalary;
    private String noticePeriod;          // Immediate | 15 days | 30 days | 60 days
    private int    revisionCount;

    // Business logic
    public void shortlist() { this.status = "Shortlisted"; }
    public void reject()    { this.status = "Rejected"; }
    public void hire()      { this.status = "Hired"; this.employerApproved = true; }
    public boolean isAccepted() { return employerApproved; }

    // Getters & Setters
    public Long   getId()                                { return id; }
    public void   setId(Long id)                         { this.id = id; }
    public String getJobTitle()                          { return jobTitle; }
    public void   setJobTitle(String t)                  { this.jobTitle = t; }
    public String getCompanyName()                       { return companyName; }
    public void   setCompanyName(String c)               { this.companyName = c; }
    public String getSeekerName()                        { return seekerName; }
    public void   setSeekerName(String s)                { this.seekerName = s; }
    public String getSeekerEmail()                       { return seekerEmail; }
    public void   setSeekerEmail(String s)               { this.seekerEmail = s; }
    public Long   getJobId()                             { return jobId; }
    public void   setJobId(Long j)                       { this.jobId = j; }
    public Long   getSeekerId()                          { return seekerId; }
    public void   setSeekerId(Long s)                    { this.seekerId = s; }
    public Long   getEmployerId()                        { return employerId; }
    public void   setEmployerId(Long e)                  { this.employerId = e; }
    public String getAppliedDate()                       { return appliedDate; }
    public void   setAppliedDate(String d)               { this.appliedDate = d; }
    public String getStatus()                            { return status; }
    public void   setStatus(String s)                    { this.status = s; }
    public boolean isEmployerApproved()                  { return employerApproved; }
    public void   setEmployerApproved(boolean e)         { this.employerApproved = e; }
    public String getRemarks()                           { return remarks; }
    public void   setRemarks(String r)                   { this.remarks = r; }
    public String getCoverLetter()                       { return coverLetter; }
    public void   setCoverLetter(String c)               { this.coverLetter = c; }
    public String getResumeUrl()                         { return resumeUrl; }
    public void   setResumeUrl(String r)                 { this.resumeUrl = r; }
    public String getExpectedSalary()                    { return expectedSalary; }
    public void   setExpectedSalary(String s)            { this.expectedSalary = s; }
    public String getNoticePeriod()                      { return noticePeriod; }
    public void   setNoticePeriod(String n)              { this.noticePeriod = n; }
    public int    getRevisionCount()                     { return revisionCount; }
    public void   setRevisionCount(int r)                { this.revisionCount = r; }
}
