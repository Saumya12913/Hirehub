package com.hirehub.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "interviews")
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String seekerName;
    private String employerName;
    private Long   applicationId;
    private Long   jobId;
    private Long   seekerId;
    private Long   employerId;
    private String jobTitle;
    private String companyName;

    private String interviewDate;
    private String interviewTime;
    private String mode;               // Online | In-Person | Phone
    private String venue;              // meeting link or address
    private String interviewStatus = "Scheduled"; // Scheduled | Completed | Cancelled | Rescheduled
    private boolean isCompleted;
    private String notes;
    private String result;             // Passed | Failed | Pending
    private String round;             // Technical | HR | Managerial | Final
    private String remarks;

    // Business logic
    public void complete(String result) { this.isCompleted = true; this.interviewStatus = "Completed"; this.result = result; }
    public void cancel()                { this.interviewStatus = "Cancelled"; }

    // Getters & Setters
    public Long   getId()                              { return id; }
    public void   setId(Long id)                       { this.id = id; }
    public String getSeekerName()                      { return seekerName; }
    public void   setSeekerName(String s)              { this.seekerName = s; }
    public String getEmployerName()                    { return employerName; }
    public void   setEmployerName(String e)            { this.employerName = e; }
    public Long   getApplicationId()                   { return applicationId; }
    public void   setApplicationId(Long a)             { this.applicationId = a; }
    public Long   getJobId()                           { return jobId; }
    public void   setJobId(Long j)                     { this.jobId = j; }
    public Long   getSeekerId()                        { return seekerId; }
    public void   setSeekerId(Long s)                  { this.seekerId = s; }
    public Long   getEmployerId()                      { return employerId; }
    public void   setEmployerId(Long e)                { this.employerId = e; }
    public String getJobTitle()                        { return jobTitle; }
    public void   setJobTitle(String t)                { this.jobTitle = t; }
    public String getCompanyName()                     { return companyName; }
    public void   setCompanyName(String c)             { this.companyName = c; }
    public String getInterviewDate()                   { return interviewDate; }
    public void   setInterviewDate(String d)           { this.interviewDate = d; }
    public String getInterviewTime()                   { return interviewTime; }
    public void   setInterviewTime(String t)           { this.interviewTime = t; }
    public String getMode()                            { return mode; }
    public void   setMode(String m)                    { this.mode = m; }
    public String getVenue()                           { return venue; }
    public void   setVenue(String v)                   { this.venue = v; }
    public String getInterviewStatus()                 { return interviewStatus; }
    public void   setInterviewStatus(String s)         { this.interviewStatus = s; }
    public boolean isCompleted()                       { return isCompleted; }
    public void   setCompleted(boolean c)              { this.isCompleted = c; }
    public String getNotes()                           { return notes; }
    public void   setNotes(String n)                   { this.notes = n; }
    public String getResult()                          { return result; }
    public void   setResult(String r)                  { this.result = r; }
    public String getRound()                           { return round; }
    public void   setRound(String r)                   { this.round = r; }
    public String getRemarks()                         { return remarks; }
    public void   setRemarks(String r)                 { this.remarks = r; }
}
