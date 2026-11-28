package com.connectly.modules.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateProfileImageRequest {
    @NotBlank(message = "Profile image is required")
    @Size(max = 500)
    private String profileImage;

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
}
