package com.example.library.service;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Member;
import com.example.library.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @Transactional
public class MemberServiceImpl implements MemberService {
    private final MemberRepository memberRepository;
    public MemberServiceImpl(MemberRepository memberRepository) { this.memberRepository = memberRepository; }
    public Member create(Member member) { return memberRepository.save(member); }
    public Member update(Long id, Member member) { Member existing = memberRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Member","id",id));
        existing.setName(member.getName()); existing.setEmail(member.getEmail()); existing.setPhone(member.getPhone());
        return memberRepository.save(existing); }
    public Member getById(Long id) { return memberRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Member","id",id)); }
    public List<Member> getAll() { return memberRepository.findAll(); }
    public void delete(Long id) { Member existing = memberRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Member","id",id)); memberRepository.delete(existing); }
}
