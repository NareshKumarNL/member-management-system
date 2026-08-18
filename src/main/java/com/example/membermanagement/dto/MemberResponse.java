package com.example.membermanagement.dto;

import com.example.membermanagement.entity.MemberStatus;

import java.time.LocalDate;

public class MemberResponse {

    private Long id;
    private String name;
    private String email;
    private MemberStatus status;
    private String designation;
    private LocalDate joinedDate;

    public MemberResponse(Long id, String name, String email, MemberStatus status, String designation, LocalDate joinedDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.status = status;
        this.designation = designation;
        this.joinedDate = joinedDate;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public String getDesignation() {
        return designation;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }
}
