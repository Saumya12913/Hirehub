package com.hirehub;

import com.hirehub.entity.*;
import com.hirehub.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired EmployerRepository    employerRepo;
    @Autowired JobSeekerRepository   seekerRepo;
    @Autowired JobRepository         jobRepo;
    @Autowired ApplicationRepository appRepo;

    @Override
    public void run(String... args) {

        // ── Employers ────────────────────────────────────────
        Employer e1 = new Employer();
        e1.setName("Ravi Kumar");   e1.setEmail("ravi@tcs.com");
        e1.setPassword("pass123");  e1.setPhone("9876543210");
        e1.setDesignation("HR Manager"); e1.setCompanyName("TCS");
        e1.setCompanyType("IT");    e1.setWebsite("https://tcs.com");
        e1.setRole("EMPLOYER");     e1.setVerifiedEmployer(true);
        e1.setSubscriptionPlan("Pro");
        employerRepo.save(e1);

        Employer e2 = new Employer();
        e2.setName("Priya Singh");  e2.setEmail("priya@infosys.com");
        e2.setPassword("pass456");  e2.setPhone("9123456789");
        e2.setDesignation("Recruiter"); e2.setCompanyName("Infosys");
        e2.setCompanyType("IT");    e2.setWebsite("https://infosys.com");
        e2.setRole("EMPLOYER");     e2.setVerifiedEmployer(true);
        employerRepo.save(e2);

        Employer e3 = new Employer();
        e3.setName("Anil Sharma");  e3.setEmail("anil@wipro.com");
        e3.setPassword("pass789");  e3.setPhone("9988776655");
        e3.setDesignation("Talent Acquisition Lead"); e3.setCompanyName("Wipro");
        e3.setCompanyType("IT");    e3.setWebsite("https://wipro.com");
        e3.setRole("EMPLOYER");     e3.setVerifiedEmployer(true);
        employerRepo.save(e3);

        // ── Job Seekers ──────────────────────────────────────
        JobSeeker s1 = new JobSeeker();
        s1.setName("Arjun Raj");       s1.setEmail("arjun@gmail.com");
        s1.setPassword("user123");     s1.setPhone("9000011111");
        s1.setQualification("B.Tech"); s1.setSkills("Java, Spring Boot, MySQL");
        s1.setExperienceYears(2);      s1.setExpectedSalary(800000);
        s1.setPreferredLocation("Chennai"); s1.setAvailabilityStatus("Actively Looking");
        s1.setCurrentDesignation("Junior Developer"); s1.setCurrentCompany("Startupzone");
        s1.setRole("SEEKER");          s1.setRating(4.5);
        seekerRepo.save(s1);

        JobSeeker s2 = new JobSeeker();
        s2.setName("Sneha Patel");     s2.setEmail("sneha@gmail.com");
        s2.setPassword("user456");     s2.setPhone("9000022222");
        s2.setQualification("MBA");    s2.setSkills("Business Analysis, Excel, SQL");
        s2.setExperienceYears(3);      s2.setExpectedSalary(900000);
        s2.setPreferredLocation("Hyderabad"); s2.setAvailabilityStatus("Open");
        s2.setCurrentDesignation("Business Analyst"); s2.setCurrentCompany("Cognizant");
        s2.setRole("SEEKER");          s2.setRating(4.2);
        seekerRepo.save(s2);

        JobSeeker s3 = new JobSeeker();
        s3.setName("Rohan Mehta");     s3.setEmail("rohan@gmail.com");
        s3.setPassword("user789");     s3.setPhone("9000033333");
        s3.setQualification("M.Tech"); s3.setSkills("Python, Machine Learning, TensorFlow");
        s3.setExperienceYears(2);      s3.setExpectedSalary(1200000);
        s3.setPreferredLocation("Pune"); s3.setAvailabilityStatus("Actively Looking");
        s3.setCurrentDesignation("ML Engineer"); s3.setCurrentCompany("DataVault");
        s3.setRole("SEEKER");          s3.setRating(4.8);
        seekerRepo.save(s3);

        // ── Jobs ─────────────────────────────────────────────
        Job j1 = new Job();
        j1.setTitle("Java Developer");      j1.setLocation("Chennai");
        j1.setSalary(800000);               j1.setRequiredExperience(2);
        j1.setRequiredQualification("B.Tech"); j1.setSkills("Java, Spring Boot, MySQL");
        j1.setCompanyName("TCS");           j1.setEmployerName("Ravi Kumar");
        j1.setEmployerId(e1.getId());       j1.setCompanyWebsite("https://tcs.com");
        j1.setJobType("Full-Time");         j1.setWorkMode("On-Site");
        j1.setCategory("IT");               j1.setStatus("Open");
        j1.setOpenings(3);                  j1.setPostedDate("2025-04-01");
        jobRepo.save(j1);

        Job j2 = new Job();
        j2.setTitle("QA Engineer");         j2.setLocation("Bangalore");
        j2.setSalary(600000);               j2.setRequiredExperience(1);
        j2.setRequiredQualification("B.Sc"); j2.setSkills("Selenium, JIRA, Manual Testing");
        j2.setCompanyName("TCS");           j2.setEmployerName("Ravi Kumar");
        j2.setEmployerId(e1.getId());       j2.setCompanyWebsite("https://tcs.com");
        j2.setJobType("Full-Time");         j2.setWorkMode("Hybrid");
        j2.setCategory("IT");               j2.setStatus("Open");
        j2.setOpenings(2);                  j2.setPostedDate("2025-04-05");
        jobRepo.save(j2);

        Job j3 = new Job();
        j3.setTitle("Business Analyst");    j3.setLocation("Hyderabad");
        j3.setSalary(900000);               j3.setRequiredExperience(3);
        j3.setRequiredQualification("MBA"); j3.setSkills("Business Analysis, SQL, Agile");
        j3.setCompanyName("Infosys");       j3.setEmployerName("Priya Singh");
        j3.setEmployerId(e2.getId());       j3.setCompanyWebsite("https://infosys.com");
        j3.setJobType("Full-Time");         j3.setWorkMode("On-Site");
        j3.setCategory("Finance");          j3.setStatus("Open");
        j3.setOpenings(1);                  j3.setPostedDate("2025-04-08");
        jobRepo.save(j3);

        Job j4 = new Job();
        j4.setTitle("Data Scientist");      j4.setLocation("Pune");
        j4.setSalary(1200000);              j4.setRequiredExperience(2);
        j4.setRequiredQualification("M.Tech"); j4.setSkills("Python, ML, TensorFlow");
        j4.setCompanyName("Infosys");       j4.setEmployerName("Priya Singh");
        j4.setEmployerId(e2.getId());       j4.setCompanyWebsite("https://infosys.com");
        j4.setJobType("Full-Time");         j4.setWorkMode("Remote");
        j4.setCategory("IT");               j4.setStatus("Open");
        j4.setOpenings(2);                  j4.setPostedDate("2025-04-10");
        jobRepo.save(j4);

        Job j5 = new Job();
        j5.setTitle("Full Stack Developer"); j5.setLocation("Chennai");
        j5.setSalary(950000);               j5.setRequiredExperience(2);
        j5.setRequiredQualification("BCA"); j5.setSkills("React, Node.js, MongoDB");
        j5.setCompanyName("Wipro");         j5.setEmployerName("Anil Sharma");
        j5.setEmployerId(e3.getId());       j5.setCompanyWebsite("https://wipro.com");
        j5.setJobType("Full-Time");         j5.setWorkMode("Hybrid");
        j5.setCategory("IT");               j5.setStatus("Open");
        j5.setOpenings(4);                  j5.setPostedDate("2025-04-12");
        jobRepo.save(j5);

        System.out.println("✅ HireHub DataSeeder — sample data loaded.");
    }
}
