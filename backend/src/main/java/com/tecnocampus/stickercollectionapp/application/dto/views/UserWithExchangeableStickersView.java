package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.application.dto.details.CollectionDetails;

import java.util.List;

public record UserWithExchangeableStickersView(UserView user, List<CollectionDetails> exchangeableStickers) {

}
