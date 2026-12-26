package com.nutritrack.nutriTrack.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.nutritrack.nutriTrack.model.UserProfile;
import com.nutritrack.nutriTrack.repository.UserProfileRepository;

@Service
public class UserProfileService {

    private final UserProfileRepository profileRepository;

    public UserProfileService(UserProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public Optional<UserProfile> getProfile() {
        return profileRepository.findProfile();
    }

    public UserProfile saveProfile(UserProfile profile) {
        return profileRepository.save(profile);
    }
}
