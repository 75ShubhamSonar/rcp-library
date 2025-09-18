package com.Rcp.Library.DTO;

import java.time.LocalDate;

public class StudentDTO {
    private Long id;
    private String name;
    private String email;
    private LocalDate joinedDate;

    private long totalIssued;
    private long activeLoans;
    private long overdueCount;

    // Getters + Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(LocalDate joinedDate) {
        this.joinedDate = joinedDate;
    }

    public long getTotalIssued() {
        return totalIssued;
    }

    public void setTotalIssued(long totalIssued) {
        this.totalIssued = totalIssued;
    }

    public long getActiveLoans() {
        return activeLoans;
    }

    public void setActiveLoans(long activeLoans) {
        this.activeLoans = activeLoans;
    }

    public long getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(long overdueCount) {
        this.overdueCount = overdueCount;
    }
}
