package com.example.interviewscaffold.service;

import com.example.interviewscaffold.dto.UserDto;
import com.example.interviewscaffold.entity.User;
import com.example.interviewscaffold.exception.ResourceNotFoundException;
import com.example.interviewscaffold.exception.ResourceAlreadyExistsException;
import com.example.interviewscaffold.mapper.UserMapper;
import com.example.interviewscaffold.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    
    public UserDto createUser(UserDto userDto) {
        log.info("Creating user with username: {}", userDto.getUsername());
        
        // Check if user already exists
        if (userRepository.existsByUsername(userDto.getUsername())) {
            throw new ResourceAlreadyExistsException("User with username '" + userDto.getUsername() + "' already exists");
        }
        
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new ResourceAlreadyExistsException("User with email '" + userDto.getEmail() + "' already exists");
        }
        
        User user = userMapper.toEntityForCreate(userDto);
        User savedUser = userRepository.save(user);
        
        log.info("User created successfully with ID: {}", savedUser.getId());
        return userMapper.toDto(savedUser);
    }
    
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        log.info("Fetching user with ID: {}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        
        return userMapper.toDto(user);
    }
    
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        log.info("Fetching all users");
        
        List<User> users = userRepository.findAll();
        return userMapper.toDtoList(users);
    }
    
    @Transactional(readOnly = true)
    public List<UserDto> searchUsersByName(String name) {
        log.info("Searching users by name: {}", name);
        
        List<User> users = userRepository.findByNameContaining(name);
        return userMapper.toDtoList(users);
    }
    
    public UserDto updateUser(Long id, UserDto userDto) {
        log.info("Updating user with ID: {}", id);
        
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        
        // Check if username is being changed and if new username already exists
        if (!existingUser.getUsername().equals(userDto.getUsername()) && 
            userRepository.existsByUsername(userDto.getUsername())) {
            throw new ResourceAlreadyExistsException("User with username '" + userDto.getUsername() + "' already exists");
        }
        
        // Check if email is being changed and if new email already exists
        if (!existingUser.getEmail().equals(userDto.getEmail()) && 
            userRepository.existsByEmail(userDto.getEmail())) {
            throw new ResourceAlreadyExistsException("User with email '" + userDto.getEmail() + "' already exists");
        }
        
        // Update fields
        existingUser.setUsername(userDto.getUsername());
        existingUser.setEmail(userDto.getEmail());
        existingUser.setFirstName(userDto.getFirstName());
        existingUser.setLastName(userDto.getLastName());
        existingUser.setUpdatedAt(LocalDateTime.now());
        
        User updatedUser = userRepository.save(existingUser);
        
        log.info("User updated successfully with ID: {}", updatedUser.getId());
        return userMapper.toDto(updatedUser);
    }
    
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);
        
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }
        
        userRepository.deleteById(id);
        log.info("User deleted successfully with ID: {}", id);
    }
    
    @Transactional(readOnly = true)
    public Optional<UserDto> getUserByUsername(String username) {
        log.info("Fetching user by username: {}", username);
        
        return userRepository.findByUsername(username)
                .map(userMapper::toDto);
    }
    
    @Transactional(readOnly = true)
    public List<UserDto> getUsersCreatedBetween(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching users created between {} and {}", startDate, endDate);
        
        List<User> users = userRepository.findByCreatedAtBetween(startDate, endDate);
        return userMapper.toDtoList(users);
    }
}
