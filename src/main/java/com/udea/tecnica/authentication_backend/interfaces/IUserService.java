package com.udea.tecnica.authentication_backend.interfaces;

import java.util.List;
import com.udea.tecnica.authentication_backend.dto.UserResponse;

public interface IUserService {
    UserResponse findById(Long id);

    List<UserResponse> findAll();
}
