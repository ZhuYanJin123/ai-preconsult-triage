package com.example.triage.web.api;

import com.example.triage.domain.User;
import com.example.triage.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户管理 REST 接口（仅管理员）。
 */
@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserApiController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<ApiDtos.UserDto> list() {
        return userRepository.findAllByOrderByIdAsc().stream().map(ApiDtos.UserDto::from).toList();
    }

    @PostMapping
    public ResponseEntity<ApiDtos.UserDto> create(@RequestBody ApiDtos.UserRequest request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().length() < 8
                || request.role() == null || request.role().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请完整填写用户名、角色和至少 8 位密码");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户名已存在");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName());
        user.setRole(request.role());
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        return ResponseEntity.ok(ApiDtos.UserDto.from(userRepository.save(user)));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiDtos.UserDto> toggle(@PathVariable Long id, Authentication authentication) {
        User user = userRepository.findById(id).orElseThrow();
        if (user.getUsername().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不能禁用当前登录账号");
        }
        user.setEnabled(!user.isEnabled());
        return ResponseEntity.ok(ApiDtos.UserDto.from(userRepository.save(user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        User user = userRepository.findById(id).orElseThrow();
        if (user.getUsername().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不能删除当前登录账号");
        }
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
