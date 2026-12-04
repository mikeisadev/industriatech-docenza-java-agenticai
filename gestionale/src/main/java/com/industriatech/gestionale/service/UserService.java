package com.industriatech.gestionale.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import com.industriatech.gestionale.entity.User;
import com.industriatech.gestionale.entity.UserPermission;
import com.industriatech.gestionale.repository.UserPermissionRepository;
import com.industriatech.gestionale.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserPermissionRepository userPermissionRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            UserPermissionRepository userPermissionRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userPermissionRepository = userPermissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).getContent();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato"));
    }

    @Transactional
    public User create(User user) {
        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Transactional
    public User registerPending(String firstname, String lastname, String email, String rawPassword) {
        validatePasswordLength(rawPassword);
        User user = User.create(
                firstname,
                lastname,
                email,
                passwordEncoder.encode(rawPassword),
                User.Role.EDITOR,
                User.AccountStatus.PENDING);
        return userRepository.save(user);
    }

    @Transactional
    public User createActive(
            String firstname,
            String lastname,
            String email,
            String rawPassword,
            User.Role role,
            List<PermissionGrant> grants) {
        validatePasswordLength(rawPassword);
        User user = User.create(
                firstname.trim(),
                lastname.trim(),
                email.trim().toLowerCase(java.util.Locale.ROOT),
                passwordEncoder.encode(rawPassword),
                role,
                User.AccountStatus.ACTIVE);
        User saved = userRepository.save(user);
        replacePermissions(saved, grants);
        return saved;
    }

    @Transactional
    public User approve(Long id, List<PermissionGrant> grants) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato"));
        user.setRole(User.Role.EDITOR);
        user.setAccountStatus(User.AccountStatus.ACTIVE);
        replacePermissions(user, grants);
        return user;
    }

    @Transactional
    public User updatePermissions(Long id, List<PermissionGrant> grants) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato"));
        replacePermissions(user, grants);
        return user;
    }

    private void replacePermissions(User user, List<PermissionGrant> grants) {
        userPermissionRepository.deleteAllByUserId(user.getId());
        List<UserPermission> permissions = grants.stream()
                .map(grant -> {
                    UserPermission permission = new UserPermission();
                    permission.setUser(user);
                    permission.setResource(grant.resource());
                    permission.setAction(grant.action());
                    permission.setFieldName(grant.fieldName());
                    return permission;
                })
                .toList();
        userPermissionRepository.saveAll(permissions);
    }

    private void validatePasswordLength(String rawPassword) {
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La password non può superare 72 byte UTF-8");
        }
    }

    @Transactional
    public User update(Long id, User user) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato");
        }
        user.setId(id);
        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato");
        }
        userRepository.deleteById(id);
    }

    public record PermissionGrant(
            UserPermission.Resource resource,
            UserPermission.Action action,
            String fieldName) {
    }
}
