package org.chitchat.service;

import org.chitchat.model.User;
import org.chitchat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public void updateLastSeen(String userId, LocalDateTime lastSeenTime) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setLastSeen(lastSeenTime);
            userRepository.save(user);
        }
    }
}
