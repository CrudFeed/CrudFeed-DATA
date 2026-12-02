package org.crudfeed.data.model;

public record FriendFlags(
        boolean isUserConfirmed,
        boolean isFriendConfirmed
) {}