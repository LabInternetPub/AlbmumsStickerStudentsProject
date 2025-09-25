package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.application.dto.details.CollectionDetails;

import java.time.LocalDateTime;

public record AchievementView(LocalDateTime completionDate, CollectionDetails collectionDetails){
}
