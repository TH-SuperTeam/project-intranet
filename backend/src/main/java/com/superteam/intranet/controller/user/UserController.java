package com.superteam.intranet.controller.user;

import com.superteam.intranet.dto.user.admin.AdminUpdateUserRequest;
import com.superteam.intranet.dto.user.auth.ChangePasswordRequest;
import com.superteam.intranet.dto.user.admin.CreateUserRequest;
import com.superteam.intranet.dto.user.profile.MyProfileResponse;
import com.superteam.intranet.dto.user.profile.UpdateProfileRequest;
import com.superteam.intranet.dto.user.admin.UpdateUserRoleRequest;
import com.superteam.intranet.dto.user.admin.UpdateUserStatusRequest;
import com.superteam.intranet.dto.user.profile.UserProfileResponse;
import com.superteam.intranet.dto.user.shared.UserResponse;

import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.service.user.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import com.superteam.intranet.model.user.UserStatus;
import org.springframework.data.domain.Page;
import com.superteam.intranet.model.school.SchoolName;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins="http://localhost:5173")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    // Skapar ett användarkonto.
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        UserResponse response = userService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    // Hämtar den inloggade användarens profil.
    @GetMapping("/me")
    public ResponseEntity<MyProfileResponse> getCurrentUser(
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        MyProfileResponse response = userService.getMyProfile(userId);

        return ResponseEntity.ok(response);
    }
    // Uppdaterar den inloggade användarens profil.
    @PatchMapping("/me")
    public ResponseEntity<MyProfileResponse> updateCurrentUser(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {

        Long userId = (Long) authentication.getPrincipal();

        MyProfileResponse updatedProfile =
                userService.updateMyProfile(userId, request);

        return ResponseEntity.ok(updatedProfile);
    }
    // Uppdaterar en användares uppgifter som administratör.
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> updateUserByAdmin(
            @PathVariable Long id,
            @Valid @RequestBody AdminUpdateUserRequest request,
            Authentication authentication) {

        Long currentUserId = (Long) authentication.getPrincipal();

        UserResponse updatedUser = userService.updateUserByAdmin(
                id,
                request,
                currentUserId
        );

        return ResponseEntity.ok(updatedUser);
    }
    // Ändrar den inloggade användarens lösenord.
    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {

        Long userId = (Long) authentication.getPrincipal();

        userService.changePassword(userId, request);

        return ResponseEntity.noContent().build();
    }
    // Hämtar en användares profil.
    @GetMapping("/{id}")
public ResponseEntity<UserProfileResponse> getUserProfile(
        @PathVariable Long id,
        Authentication authentication) {

    Long currentUserId = (Long) authentication.getPrincipal();

    UserProfileResponse profile =
            userService.getUserProfileById(id, currentUserId);

    return ResponseEntity.ok(profile);
}
    // Uppdaterar en användares aktiva status.
    @PatchMapping("/{id}/status")
public ResponseEntity<UserResponse> updateUserStatus(
        @PathVariable Long id,
        @Valid @RequestBody UpdateUserStatusRequest request,
        Authentication authentication) {

    Long currentUserId = (Long) authentication.getPrincipal();

    UserResponse updatedUser =
            userService.updateUserStatus(id, request, currentUserId);

    return ResponseEntity.ok(updatedUser);
}
// Uppdaterar en användares behörighetsroll.
@PatchMapping("/{id}/role")
public UserResponse updateUserRole(
        @PathVariable Long id,
        @Valid @RequestBody UpdateUserRoleRequest request,
        Authentication authentication) {

    Long currentUserId = (Long) authentication.getPrincipal();

    return userService.updateUserRole(id, request, currentUserId);
}
    // Hämtar en filtrerad och sidindelad lista över användare.
    @GetMapping
    public ResponseEntity<Page<?>> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SchoolName school,
            @RequestParam(required = false) Long programId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(required = false) UserType userType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                userService.getUsers(
                        search,
                        school,
                        programId,
                        classId,
                        status,
                        userType,
                        page,
                        size,
                        userId
                )
        );
    }

}