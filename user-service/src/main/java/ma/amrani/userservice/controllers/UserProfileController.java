package ma.amrani.userservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.amrani.userservice.dtos.UserProfileRequest;
import ma.amrani.userservice.dtos.UserProfileResponse;
import ma.amrani.userservice.services.UserProfileService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserProfileController {
    private final UserProfileService userProfileService;

    @GetMapping("/me")
    UserProfileResponse getMyProfile(@AuthenticationPrincipal Jwt jwt){
        return this.userProfileService.getOrCreateMyProfile(
                jwt.getSubject(),
                jwt.getClaimAsString("email"),
                jwt.getClaimAsString("given_name"),
                jwt.getClaimAsString("family_name")
        );
    }

    @PutMapping("/me")
    UserProfileResponse updateMyProfile(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid UserProfileRequest request){
        return this.userProfileService.updateProfile(jwt.getSubject(), request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    Page<UserProfileResponse> getUsers(@PageableDefault(size=20, page=0) Pageable pageable){
        return this.userProfileService.geUsers(pageable);
    }

}
