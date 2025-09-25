package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Role;
import com.tecnocampus.stickercollectionapp.domain.User;

public record UserView(String name, String secondName, String email, Role role){
    public UserView(User user) {
        this(user.getName(), user.getSecondName(), user.getEmail(), user.getRole());
    }
}
