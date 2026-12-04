package com.industriatech.gestionale.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.industriatech.gestionale.entity.User;
import com.industriatech.gestionale.entity.UserPermission;
import com.industriatech.gestionale.repository.UserPermissionRepository;
import com.industriatech.gestionale.repository.UserRepository;
import com.industriatech.gestionale.service.UserService;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserRepository userRepository;
    private final UserPermissionRepository userPermissionRepository;
    private final UserService userService;

    public AdminUserController(
            UserRepository userRepository,
            UserPermissionRepository userPermissionRepository,
            UserService userService) {
        this.userRepository = userRepository;
        this.userPermissionRepository = userPermissionRepository;
        this.userService = userService;
    }

    @GetMapping
    public List<UserView> listUsers() {
        return userRepository.findAll().stream().map(this::toView).toList();
    }

    @PostMapping
    public UserView createUser(@Valid @RequestBody CreateUserRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "L'indirizzo email è già registrato");
        }
        User user = userService.createActive(
                request.firstname(),
                request.lastname(),
                request.email(),
                request.password(),
                request.role(),
                toGrants(request.permissions()));
        return toView(user);
    }

    @PostMapping("/{id}/approve")
    public UserView approve(@PathVariable Long id, @Valid @RequestBody PermissionRequest request) {
        return toView(userService.approve(id, toGrants(request.permissions())));
    }

    @PutMapping("/{id}/permissions")
    public UserView updatePermissions(@PathVariable Long id, @Valid @RequestBody PermissionRequest request) {
        return toView(userService.updatePermissions(id, toGrants(request.permissions())));
    }

    @PatchMapping("/{id}/status")
    public UserView updateStatus(@PathVariable Long id, @Valid @RequestBody AccountStatusRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato"));
        user.setAccountStatus(request.accountStatus());
        return toView(userRepository.save(user));
    }

    private UserView toView(User user) {
        List<PermissionView> permissions = userPermissionRepository.findAllByUserId(user.getId()).stream()
                .map(permission -> new PermissionView(
                        permission.getResource(),
                        permission.getAction(),
                        permission.getFieldName()))
                .toList();
        return new UserView(
                user.getId(),
                user.getPublicId(),
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getRole(),
                user.getAccountStatus(),
                permissions);
    }

    private List<UserService.PermissionGrant> toGrants(List<PermissionView> permissions) {
        return permissions.stream()
                .map(permission -> new UserService.PermissionGrant(
                        permission.resource(),
                        permission.action(),
                        permission.fieldName()))
                .toList();
    }

    public record CreateUserRequest(
            @NotBlank @Size(max = 100) String firstname,
            @NotBlank @Size(max = 100) String lastname,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 12, max = 72) String password,
            @NotNull User.Role role,
            @NotNull List<@Valid PermissionView> permissions) {
    }

    public record PermissionRequest(@NotNull List<@Valid PermissionView> permissions) {
    }

    public record AccountStatusRequest(@NotNull User.AccountStatus accountStatus) {
    }

    public record PermissionView(
            @NotNull UserPermission.Resource resource,
            @NotNull UserPermission.Action action,
            @Size(max = 50) String fieldName) {
    }

    public record UserView(
            Long id,
            UUID publicId,
            String firstname,
            String lastname,
            String email,
            User.Role role,
            User.AccountStatus accountStatus,
            List<PermissionView> permissions) {
    }
}
