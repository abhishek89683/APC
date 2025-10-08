package com.example.library.controller;
import com.example.library.model.Member;
import com.example.library.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/members")
public class MemberController {
    private final MemberService memberService;
    public MemberController(MemberService memberService) { this.memberService = memberService; }
    @GetMapping public List<Member> getAllMembers() { return memberService.getAll(); }
    @GetMapping("/{id}") public ResponseEntity<Member> getMemberById(@PathVariable Long id) { return ResponseEntity.ok(memberService.getById(id)); }
    @PostMapping public ResponseEntity<Member> createMember(@Valid @RequestBody Member member) {
        Member created = memberService.create(member); return new ResponseEntity<>(created, HttpStatus.CREATED); }
    @PutMapping("/{id}") public ResponseEntity<Member> updateMember(@PathVariable Long id, @Valid @RequestBody Member member) {
        Member updated = memberService.update(id, member); return ResponseEntity.ok(updated); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteMember(@PathVariable Long id) {
        memberService.delete(id); return ResponseEntity.noContent().build(); }
}
