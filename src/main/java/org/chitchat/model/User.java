package org.chitchat.model;

import java.time.LocalDateTime;
import java.util.List;

public class User {

    private int id;
    private LocalDateTime createdAt;
    private List<Chat> chatList;
}
