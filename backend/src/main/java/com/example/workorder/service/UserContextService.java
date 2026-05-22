package com.example.workorder.service;

import com.example.workorder.entity.AppUser;

public interface UserContextService {

    AppUser requireUser(String usernameHeader);

    AppUser requireAdmin(String usernameHeader);
}
