package com.bidforsure.tools.users.services;

import com.bidforsure.tools.users.repositories.UserRepo;
import lombok.AllArgsConstructor;
import lombok.Setter;

@Setter
@AllArgsConstructor
public class UserServiceImpl implements UserService{
    private UserRepo userRepo;
}
