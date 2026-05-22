package com.example.workorder.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.example.workorder.entity.AppUser;
import com.example.workorder.exception.UnauthorizedException;
import com.example.workorder.repository.AppUserRepository;
import com.example.workorder.service.UserContextService;

@Service
public class UserContextServiceImpl implements UserContextService {

    private final AppUserRepository appUserRepository;

    public UserContextServiceImpl(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public AppUser requireUser(String usernameHeader) {
        if (StringUtils.isBlank(usernameHeader)) {
            throw new UnauthorizedException("缺少X-User请求头，请先登录");
        }
        return appUserRepository.findByUsernameAndEnabledTrue(usernameHeader)
            .orElseThrow(() -> new UnauthorizedException("用户不存在或已禁用"));
    }

    @Override
    public AppUser requireAdmin(String usernameHeader) {
        AppUser user = requireUser(usernameHeader);
        if (!"ADMIN".equalsIgnoreCase(user.getRoleCode())) {
            throw new UnauthorizedException("当前用户无管理员权限");
        }
        return user;
    }
}
