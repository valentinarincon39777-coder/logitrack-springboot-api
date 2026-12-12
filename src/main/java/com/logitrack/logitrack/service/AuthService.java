package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.request.LoginRequestDto;
import com.logitrack.logitrack.dto.response.LoginResponseDto;

public interface AuthService {

    LoginResponseDto login(LoginRequestDto dto);

}