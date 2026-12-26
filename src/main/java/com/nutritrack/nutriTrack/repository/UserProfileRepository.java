
package com.nutritrack.nutriTrack.repository;

import java.util.Optional;

import com.nutritrack.nutriTrack.model.UserProfile;

public interface UserProfileRepository {

    Optional<UserProfile> findProfile();

    UserProfile save(UserProfile profile);
}
