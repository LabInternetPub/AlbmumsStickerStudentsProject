package com.tecnocampus.stickercollectionapp.application.service;

import com.tecnocampus.stickercollectionapp.application.dto.UserDTO;
import com.tecnocampus.stickercollectionapp.application.dto.details.ForumMessageDetails;
import com.tecnocampus.stickercollectionapp.application.dto.views.ForumLeaderboardView;
import com.tecnocampus.stickercollectionapp.application.dto.views.ForumMessageView;
import com.tecnocampus.stickercollectionapp.application.dto.views.UserView;

import com.tecnocampus.stickercollectionapp.application.exceptions.UserRegistrationdException;
import com.tecnocampus.stickercollectionapp.application.mapper.MapperHelper;
import com.tecnocampus.stickercollectionapp.domain.Forum;
import com.tecnocampus.stickercollectionapp.domain.ForumMessage;
import com.tecnocampus.stickercollectionapp.domain.User;
import com.tecnocampus.stickercollectionapp.persistence.ForumMessageRepository;
import com.tecnocampus.stickercollectionapp.persistence.UserRepository;
import com.tecnocampus.stickercollectionapp.persistence.ForumRepository;
import com.tecnocampus.stickercollectionapp.util.ServiceHelper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ForumService {

    private final ForumRepository forumRepository;
    private final UserRepository userRepository;
    private final ForumMessageRepository forumMessageRepository;
    private final ServiceHelper helper;

    public ForumService(ForumRepository forumRepository, UserRepository userRepository, ForumMessageRepository forumMessageRepository, ServiceHelper helper) {
        this.forumRepository = forumRepository;
        this.userRepository = userRepository;
        this.forumMessageRepository = forumMessageRepository;
        this.helper = helper;
    }

    @Transactional
    public UserDTO unregisterUserFromForum(Long forumId, String user_email) throws Exception {
        Forum forum = helper.findEntityOrThrow(forumId.intValue(), forumRepository, "Forum");
        User user = helper.findEntityOrThrow(user_email, userRepository, "User");
        user.unregisterFromForum(forum);
        return MapperHelper.mapUserToDTO(user);
    }

    public List<ForumMessageDetails> getMessagesFromDate(String user_email, Long forumId, LocalDateTime fromDate) throws Exception {
        Forum forum = helper.findEntityOrThrow(forumId.intValue(), forumRepository, "Forum");
        User user = helper.findEntityOrThrow(user_email, userRepository, "User");
        if(!user.isAdmin())
            checkIfUserIsRegisteredToForum(user, forum);
        if(fromDate == null) {
            fromDate = LocalDateTime.now().minusDays(7);
        }
        return forumMessageRepository.findByForumAndDateSentAfterOrderByDateSentAsc(forum, fromDate, user);
    }

    private void checkIfUserIsRegisteredToForum(User user, Forum forum) throws UserRegistrationdException {
        if(!user.checkIfRegisteredToForum(forum))
            throw new UserRegistrationdException("User is not registered to this forum");
    }

    public ForumMessageView sendMessageToForum(Long forumId, String user_email, String content) throws Exception {
        Forum forum = helper.findEntityOrThrow(forumId.intValue(), forumRepository, "Forum");
        User user = helper.findEntityOrThrow(user_email, userRepository, "User");
        if(!user.isAdmin())
            checkIfUserIsRegisteredToForum(user, forum);
        ForumMessage message = new ForumMessage(user,forum, content);
        forumMessageRepository.save(message);
        return new ForumMessageView("Forum for album " + forum.getAlbum().getName(), user.getEmail(), content, message.getDateSent());
    }

    public List<UserView> getUsersFromForum(Forum forum) {
        return userRepository.listUsersByForum(forum);
    }

    public List<ForumLeaderboardView> getForumsOrderedByMessages() {
        return forumRepository.listByMessagesSent();
    }
}