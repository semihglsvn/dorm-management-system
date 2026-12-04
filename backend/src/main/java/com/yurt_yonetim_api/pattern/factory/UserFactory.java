package com.yurt_yonetim_api.pattern.factory;

import com.yurt_yonetim_api.dto.UserCreateRequest;
import com.yurt_yonetim_api.model.BaseUser;
import com.yurt_yonetim_api.model.Role;

public interface UserFactory {
    Role supportedRole();
    BaseUser createUser(UserCreateRequest request, String encodedPassword);
}