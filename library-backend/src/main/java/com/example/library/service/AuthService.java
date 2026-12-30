package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.common.constants.RoleConstants;
import com.example.library.common.exception.BusinessException;
import com.example.library.common.result.ResultCode;
import com.example.library.dto.LoginRequest;
import com.example.library.dto.RegisterRequest;
import com.example.library.entity.SysRole;
import com.example.library.entity.SysUser;
import com.example.library.entity.SysUserRole;
import com.example.library.mapper.SysRoleMapper;
import com.example.library.mapper.SysUserMapper;
import com.example.library.mapper.SysUserRoleMapper;
import com.example.library.security.CustomUserDetails;
import com.example.library.security.JwtTokenProvider;
import com.example.library.security.SecurityUtils;
import com.example.library.vo.LoginVO;
import com.example.library.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务：注册 / 登录 / 退出 / 当前用户信息
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 登录
     */
    public LoginVO login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (DisabledException e) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        } catch (BadCredentialsException e) {
            // 不泄露“用户不存在”还是“密码错误”
            throw new BusinessException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(userDetails);
        return new LoginVO(token, "Bearer", expiration);
    }

    /**
     * 注册：新用户默认分配最低权限角色 READER
     */
    public void register(RegisterRequest request) {
        // 用户名唯一性校验
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.USERNAME_ALREADY_EXISTS);
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // BCrypt 加盐哈希
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setStatus(1);
        user.setTokenVersion(0);
        user.setDeleted(0);
        userMapper.insert(user);

        // 分配默认角色 READER
        SysRole readerRole = roleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, RoleConstants.READER));
        if (readerRole != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(user.getId());
            ur.setRoleId(readerRole.getId());
            userRoleMapper.insert(ur);
        }
    }

    /**
     * 退出登录：递增 tokenVersion，使当前 Token 服务端失效
     */
    public void logout() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setTokenVersion((user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1);
        userMapper.updateById(user);
    }

    /**
     * 当前登录用户信息（含角色与权限列表）
     */
    public UserInfoVO me() {
        CustomUserDetails details = SecurityUtils.getCurrentUserDetails();
        if (details == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        SysUser u = details.getUser();
        return UserInfoVO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .nickname(u.getNickname())
                .email(u.getEmail())
                .phone(u.getPhone())
                .status(u.getStatus())
                .roles(details.getRoleCodes())
                .permissions(details.getPermissions())
                .build();
    }
}
