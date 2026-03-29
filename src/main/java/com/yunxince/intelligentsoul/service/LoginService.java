package com.yunxince.intelligentsoul.service;

import com.yunxince.intelligentsoul.entity.dto.UserLoginDTO;

public interface LoginService {
    String login(UserLoginDTO dto);
}
