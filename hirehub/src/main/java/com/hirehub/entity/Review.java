package com.hirehub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long   jobId;
    private Long   seekerId;
    private Long   employerId;
    private String reviewerName;
    private String reviewedName;
    private String reviewerRole;  // SEEKER | EMPLOYER

    @Min(1) @Max(5)
    private int rating;

    @Column(length = 1000)
    private String comment;

    private String reviewDate;
    private boolean isVerified = false;

    // Getters & Setters
    public Long   getId()                          { return id; }
    public void   setId(Long id)                   { this.id = id; }
    public Long   getJobId()                       { return jobId; }
    public void   setJobId(Long j)                 { this.jobId = j; }
    public Long   getSeekerId()                    { return seekerId; }
    public void   setSeekerId(Long s)              { this.seekerId = s; }
    public Long   getEmployerId()                  { return employerId; }
    public void   setEmployerId(Long e)            { this.employerId = e; }
    public String getReviewerName()                { return reviewerName; }
    public void   setReviewerName(String r)        { this.reviewerName = r; }
    public String getReviewedName()                { return reviewedName; }
    public void   setReviewedName(String r)        { this.reviewedName = r; }
    public String getReviewerRole()                { return reviewerRole; }
    public void   setReviewerRole(String r)        { this.reviewerRole = r; }
    public int    getRating()                      { return rating; }
    public void   setRating(int r)                 { this.rating = r; }
    public String getComment()                     { return comment; }
    public void   setComment(String c)             { this.comment = c; }
    public String getReviewDate()                  { return reviewDate; }
    public void   setReviewDate(String d)          { this.reviewDate = d; }
    public boolean isVerified()                    { return isVerified; }
    public void   setVerified(boolean v)           { this.isVerified = v; }
}
