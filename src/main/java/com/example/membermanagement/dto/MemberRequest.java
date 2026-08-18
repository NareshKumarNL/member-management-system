package com.example.membermanagement.dto;

import com.example.membermanagement.entity.MemberStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class MemberRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be 100 characters or less")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must be 150 characters or less")
    private String email;

    @NotNull(message = "Status is required")
    private MemberStatus status;

    @NotBlank(message = "Designation is required")
    @Size(max = 100, message = "Designation must be 100 characters or less")
    private String designation;

    @NotNull(message = "Joined date is required")
    private LocalDate joinedDate;

    public MemberRequest() {
    }

    public MemberRequest(String name, String email, MemberStatus status, String designation, LocalDate joinedDate) {
        this.name = name;
        this.email = email;
        this.status = status;
        this.designation = designation;
        this.joinedDate = joinedDate;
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

    public MemberStatus getStatus() {
        return status;
    }

    public void setStatus(MemberStatus status) {
        this.status = status;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(LocalDate joinedDate) {
        this.joinedDate = joinedDate;
    }
}
