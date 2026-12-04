package com.industriatech.gestionale.controller;

import java.util.UUID;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UserRepository userRepository;
    private final UserPermissionRepository userPermissionRepository;
    private final UserService userService;

    public AuthController(
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            UserRepository userRepository,
            UserPermissionRepository userPermissionRepository,
            UserService userService) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.userRepository = userRepository;
        this.userPermissionRepository = userPermissionRepository;
        this.userService = userService;
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken csrfToken) {
        return new CsrfResponse(csrfToken.getToken());
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegistrationRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (!userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            userService.registerPending(
                    request.firstname().trim(),
                    request.lastname().trim(),
                    normalizedEmail,
                    request.password());
        }

        return ResponseEntity.accepted().body(new RegistrationResponse(
                "Registrazione ricevuta. L'account sarà utilizzabile dopo l'approvazione dell'amministratore."));
    }

    @PostMapping("/login")
    public UserProfile login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.email().trim().toLowerCase(),
                        request.password()));

        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return currentUser(authentication);
    }

    @GetMapping("/me")
    public UserProfile me(Authentication authentication) {
        return currentUser(authentication);
    }

    private UserProfile currentUser(Authentication authentication) {
        User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        List<PermissionView> permissions = userPermissionRepository.findAllByUserId(user.getId()).stream()
                .map(permission -> new PermissionView(
                        permission.getResource(),
                        permission.getAction(),
                        permission.getFieldName()))
                .toList();
                
        return new UserProfile(
                user.getId(),
                user.getPublicId(),
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getRole(),
                user.getAccountStatus(),
                permissions);
    }

    public record CsrfResponse(String token) {
    }

    public record RegistrationRequest(
            @NotBlank @Size(max = 100) String firstname,
            @NotBlank @Size(max = 100) String lastname,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 12, max = 72) String password) {
    }

    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank String password) {
    }

    public record RegistrationResponse(String message) {
    }

    public record PermissionView(
            UserPermission.Resource resource,
            UserPermission.Action action,
            String fieldName) {
    }

    public record UserProfile(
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
