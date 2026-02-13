package com.bidforsure.tools.users.services;


import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.repositories.UserRepo;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private UserRepo userRepository;

    private ModelMapper mapper;

    @Override
    public UserDetailsService userDetailsService() {
        return email -> {
            User user = this.userRepository.findByEmail(email);
            if (user == null) {
                throw new UsernameNotFoundException("User not found");
            }
            return this.mapper.map(user, new TypeToken<UserDetails>() {
            }.getType());
        };
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = this.userRepository.findByEmail(username);
        if (user == null) {
            System.out.println("no user found");
            throw new UsernameNotFoundException("no user found!");
        }
        return user;
    }

    @Override
    public User userByEmail(String email) {
        return this.userRepository.findByEmail(email);
    }

    @Override
    public User createUser(User newUser) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        return this.userRepository.save(newUser);

}
    @Override
    public User getUserByPhoneNumber(String phoneNumber) {
        return userRepository.getUserByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("User not found with phone number: " + phoneNumber));
    }

    @Override
    public Page<User> getAllUsers(Integer start, Integer size) {
        Pageable pageable = PageRequest.of(start, size);
        return this.userRepository.findAll(pageable);
    }

    @Override
    public Page<User> getAllUsersByRole(UserRole role, Integer start, Integer size) {
        Pageable pageable = PageRequest.of(start, size);
        return this.userRepository.findAllByRole(role, pageable);
    }

    @Override
    public void updateUser(User user) {
        this.userRepository.save(user);
    }

}
