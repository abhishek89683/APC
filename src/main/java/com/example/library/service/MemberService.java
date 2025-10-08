package com.example.library.service;
import com.example.library.model.Member;
import java.util.List;
public interface MemberService {
    Member create(Member member); Member update(Long id, Member member); Member getById(Long id);
    List<Member> getAll(); void delete(Long id);
}
