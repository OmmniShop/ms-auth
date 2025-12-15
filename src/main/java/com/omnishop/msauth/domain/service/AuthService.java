package com.omnishop.msauth.domain.service;

import com.omnishop.common.auth.LoginRequestDTO;
import com.omnishop.common.auth.LoginResponseDTO;

public interface AuthService {

    LoginResponseDTO login(LoginRequestDTO request);

    void Logout(String token);

}
