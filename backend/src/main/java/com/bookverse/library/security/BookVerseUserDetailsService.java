package com.bookverse.library.security;

import com.bookverse.library.entity.Member;
import com.bookverse.library.repository.MemberRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class BookVerseUserDetailsService implements UserDetailsService {
    private final MemberRepository memberRepository;

    public BookVerseUserDetailsService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Member m = memberRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No BookVerse account found for " + email));
        return new BookVersePrincipal(m);
    }
}
