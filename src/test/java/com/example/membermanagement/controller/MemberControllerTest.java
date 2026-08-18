package com.example.membermanagement.controller;

import com.example.membermanagement.dto.MemberRequest;
import com.example.membermanagement.dto.MemberResponse;
import com.example.membermanagement.entity.MemberStatus;
import com.example.membermanagement.exception.GlobalExceptionHandler;
import com.example.membermanagement.exception.MemberNotFoundException;
import com.example.membermanagement.service.MemberService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MemberController.class)
@ContextConfiguration(classes = {MemberController.class, GlobalExceptionHandler.class})
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MemberService memberService;

    @Test
    void createMemberReturnsCreatedMember() throws Exception {
        MemberRequest request = sampleRequest();
        MemberResponse response = sampleResponse(1L);

        when(memberService.createMember(any(MemberRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Asha Kumar"))
                .andExpect(jsonPath("$.email").value("asha@example.com"));
    }

    @Test
    void getAllMembersReturnsMembers() throws Exception {
        when(memberService.getAllMembers()).thenReturn(List.of(sampleResponse(1L)));

        mockMvc.perform(get("/api/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void getMemberByIdReturnsNotFoundWhenMissing() throws Exception {
        when(memberService.getMemberById(99L)).thenThrow(new MemberNotFoundException(99L));

        mockMvc.perform(get("/api/members/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Member not found with id: 99"));
    }

    @Test
    void createMemberReturnsBadRequestForValidationErrors() throws Exception {
        MemberRequest request = new MemberRequest("", "not-an-email", null, "", null);

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.status").exists())
                .andExpect(jsonPath("$.fieldErrors.designation").exists())
                .andExpect(jsonPath("$.fieldErrors.joinedDate").exists());
    }

    @Test
    void deleteMemberReturnsNoContent() throws Exception {
        doNothing().when(memberService).deleteMember(1L);

        mockMvc.perform(delete("/api/members/1"))
                .andExpect(status().isNoContent());
    }

    private MemberRequest sampleRequest() {
        return new MemberRequest(
                "Asha Kumar",
                "asha@example.com",
                MemberStatus.ACTIVE,
                "Software Engineer",
                LocalDate.of(2026, 8, 1)
        );
    }

    private MemberResponse sampleResponse(Long id) {
        return new MemberResponse(
                id,
                "Asha Kumar",
                "asha@example.com",
                MemberStatus.ACTIVE,
                "Software Engineer",
                LocalDate.of(2026, 8, 1)
        );
    }
}
