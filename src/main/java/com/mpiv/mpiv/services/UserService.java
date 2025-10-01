package com.mpiv.mpiv.services;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.UserRequestDTO;
import com.mpiv.mpiv.mappers.FarmerMapper;
import com.mpiv.mpiv.models.User;
import com.mpiv.mpiv.repositories.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FarmerMapper farmerMapper;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       FarmerMapper farmerMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.farmerMapper = farmerMapper;
    }

    public FarmerResponseDTO register(UserRequestDTO request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }

        User user = new User();
        user.setName(request.getName());
        user.setTaxId(request.getTaxId());
        user.setEmail(request.getEmail().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User saved = userRepository.save(user);
        return farmerMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public User getEntityByEmail(String email) {
        return userRepository.findWithPasturesByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public FarmerResponseDTO toDto(User user) {
        return farmerMapper.toDto(user);
    }
}
