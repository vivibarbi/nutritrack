package com.nutritrack.nutriTrack.auth;

public record AuthenticatedUser(
    String googleId,
    String name,
    String email,
    String picture
) {}
