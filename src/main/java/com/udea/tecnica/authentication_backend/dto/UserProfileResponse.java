package com.udea.tecnica.authentication_backend.dto;

import java.time.LocalDate;
import com.udea.tecnica.authentication_backend.model.DocumentType;
import com.udea.tecnica.authentication_backend.model.UserProfile;

public record UserProfileResponse(
        Long id,
        Long userId,
        DocumentType documentType,
        String documentNumber,
        String address,
        String city,
        String phone,
        LocalDate birthDate) {

    public static UserProfileResponse from(UserProfile profile) {
        return new UserProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getDocumentType(),
                profile.getDocumentNumber(),
                profile.getAddress(),
                profile.getCity(),
                profile.getPhone(),
                profile.getBirthDate());
    }
}
