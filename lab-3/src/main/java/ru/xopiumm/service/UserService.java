package ru.xopiumm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.xopiumm.exception.AlreadyExistsException;
import ru.xopiumm.exception.NotFoundException;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Role;
import ru.xopiumm.model.User;
import ru.xopiumm.repository.OwnerRepository;
import ru.xopiumm.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final OwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return user;
    }

    @Transactional
    public User createUser(String username, String password, Role role, Long ownerId) {
        if (userRepository.existsByUsername(username)) {
            throw new AlreadyExistsException("Username " + username + " already exists");
        }

        Owner owner = null;
        if (ownerId != null) {
            owner = ownerRepository.findById(ownerId)
                    .orElseThrow(() -> new NotFoundException("Owner not found: " + ownerId));

            User existingUser = userRepository.findByOwnerId(ownerId);
            if (existingUser != null) {
                throw new AlreadyExistsException("Owner already linked to another user");
            }
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .owner(owner)
                .build();

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    @Transactional(readOnly = true)
    public User getUserByOwnerId(Long ownerId) {
        return userRepository.findByOwnerId(ownerId);
    }
}
