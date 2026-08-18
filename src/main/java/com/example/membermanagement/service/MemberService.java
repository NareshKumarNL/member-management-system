package com.example.membermanagement.service;

import com.example.membermanagement.dto.MemberRequest;
import com.example.membermanagement.dto.MemberResponse;
import com.example.membermanagement.entity.Member;
import com.example.membermanagement.exception.DuplicateEmailException;
import com.example.membermanagement.exception.MemberNotFoundException;
import com.example.membermanagement.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public MemberResponse createMember(MemberRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        Member member = new Member(
                request.getName(),
                request.getEmail(),
                request.getStatus(),
                request.getDesignation(),
                request.getJoinedDate()
        );

        Member savedMember = memberRepository.save(member);
        return toResponse(savedMember);
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> getAllMembers() {
        return memberRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        Member member = findMemberById(id);
        return toResponse(member);
    }

    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = findMemberById(id);

        memberRepository.findByEmail(request.getEmail())
                .filter(existingMember -> !existingMember.getId().equals(id))
                .ifPresent(existingMember -> {
                    throw new DuplicateEmailException(request.getEmail());
                });

        member.setName(request.getName());
        member.setEmail(request.getEmail());
        member.setStatus(request.getStatus());
        member.setDesignation(request.getDesignation());
        member.setJoinedDate(request.getJoinedDate());

        return toResponse(member);
    }

    public void deleteMember(Long id) {
        Member member = findMemberById(id);
        memberRepository.delete(member);
    }

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }

    private MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getStatus(),
                member.getDesignation(),
                member.getJoinedDate()
        );
    }
}
