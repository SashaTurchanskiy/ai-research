package com.research.user;

import com.research.common.ApiResponse;
import com.research.security.CurrentUser;
import com.research.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMe(@CurrentUser UUID userId) throws Exception {

        User user = userService.getUserById(userId);
        UserResponse response = UserResponse.from(user);

        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
