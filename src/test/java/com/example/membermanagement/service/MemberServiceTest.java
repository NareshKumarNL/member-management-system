package com.example.membermanagement.service;

import com.example.membermanagement.dto.MemberRequest;
import com.example.membermanagement.dto.MemberResponse;
import com.example.membermanagement.entity.Member;
import com.example.membermanagement.entity.MemberStatus;
import com.example.membermanagement.exception.DuplicateEmailException;
import com.example.membermanagement.exception.MemberNotFoundException;
import com.example.membermanagement.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    void createMemberReturnsSavedMember() {
        MemberRequest request = sampleRequest();
        Member savedMember = sampleMember(1L);

        when(memberRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenReturn(savedMember);

        MemberResponse response = memberService.createMember(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Asha Kumar");
        assertThat(response.getEmail()).isEqualTo("asha@example.com");
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void createMemberThrowsWhenEmailAlreadyExists() {
        MemberRequest request = sampleRequest();

        when(memberRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> memberService.createMember(request))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("asha@example.com");
    }

    @Test
    void getMemberByIdThrowsWhenMemberDoesNotExist() {
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> memberService.getMemberById(99L))
                .isInstanceOf(MemberNotFoundException.class)
                .hasMessage("Member not found with id: 99");
    }

    @Test
    void updateMemberChangesExistingMember() {
        Member existingMember = sampleMember(1L);
        MemberRequest request = new MemberRequest(
                "Ravi Mehta",
                "ravi@example.com",
                MemberStatus.INACTIVE,
                "QA Engineer",
                LocalDate.of(2026, 8, 5)
        );

        when(memberRepository.findById(1L)).thenReturn(Optional.of(existingMember));
        when(memberRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        MemberResponse response = memberService.updateMember(1L, request);

        assertThat(response.getName()).isEqualTo("Ravi Mehta");
        assertThat(response.getEmail()).isEqualTo("ravi@example.com");
        assertThat(response.getStatus()).isEqualTo(MemberStatus.INACTIVE);
        assertThat(response.getDesignation()).isEqualTo("QA Engineer");
    }

    @Test
    void deleteMemberDeletesExistingMember() {
        Member existingMember = sampleMember(1L);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(existingMember));

        memberService.deleteMember(1L);

        verify(memberRepository).delete(existingMember);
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

    private Member sampleMember(Long id) {
        Member member = new Member(
                "Asha Kumar",
                "asha@example.com",
                MemberStatus.ACTIVE,
                "Software Engineer",
                LocalDate.of(2026, 8, 1)
        );
        member.setId(id);
        return member;
    }
}
