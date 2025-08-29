package hello.redis.redis_abstract.member;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/{id}")
    public Member get(@PathVariable Long id) {
        return memberService.getMember(id);
    }

    @PostMapping
    public Member save(@RequestBody Member m) {
        return memberService.save(m);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        memberService.delete(id);
        return "deleted";
    }
}
