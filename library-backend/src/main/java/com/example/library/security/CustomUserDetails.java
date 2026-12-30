package com.example.library.security;

import com.example.library.entity.SysUser;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 自定义用户详情：封装用户实体 + 角色编码 + 权限编码
 * 权限编码直接作为 Authority，供 @PreAuthorize("hasAuthority('xxx')") 校验
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final SysUser user;
    private final List<String> roleCodes;
    private final List<String> permissions;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(SysUser user, List<String> roleCodes, List<String> permissions) {
        this.user = user;
        this.roleCodes = roleCodes;
        this.permissions = permissions;
        // 权限编码 + ROLE_ 前缀角色编码 共同作为 GrantedAuthority
        List<GrantedAuthority> auths = Stream.concat(
                permissions.stream().map(SimpleGrantedAuthority::new),
                roleCodes.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r))
        ).collect(Collectors.toList());
        this.authorities = auths;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.getStatus() != null && user.getStatus() == 1;
    }
}
