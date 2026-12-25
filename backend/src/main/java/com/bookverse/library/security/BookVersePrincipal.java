package com.bookverse.library.security;

import com.bookverse.library.entity.Member;
import com.bookverse.library.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

public class BookVersePrincipal implements UserDetails {
    private final Long id;
    private final String memberCode;
    private final String fullName;
    private final String email;
    private final String password;
    private final Role role;
    private final String department;
    private final String avatarColor;
    private final boolean active;

    public BookVersePrincipal(Member m) {
        this.id = m.getId();
        this.memberCode = m.getMemberCode();
        this.fullName = m.getFullName();
        this.email = m.getEmail();
        this.password = m.getPasswordHash();
        this.role = m.getRole();
        this.department = m.getDepartment();
        this.avatarColor = m.getAvatarColor();
        this.active = m.isActive();
    }

    public Long getId() { return id; }
    public String getMemberCode() { return memberCode; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public String getDepartment() { return department; }
    public String getAvatarColor() { return avatarColor; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority("ROLE_" + role.name())); }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return active; }
}
