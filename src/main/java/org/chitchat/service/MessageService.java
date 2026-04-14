package org.chitchat.service;

import lombok.extern.slf4j.Slf4j;
import org.chitchat.model.*;
import org.chitchat.repository.ChatParticipantRepository;
import org.chitchat.repository.ChatRepository;
import org.chitchat.repository.MessageRepository;
import org.chitchat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.chitchat.util.Constants.*;

@Slf4j
@Service
public class MessageService {

    @Autowired
    private ChatRepository chatRepository;
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private MessageDeliveryService messageDeliveryService;
    @Autowired
    private OnlineUserService onlineUserService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ChatParticipantRepository chatParticipantRepository;


    @Transactional
    public void processMessage(MessagePayload payload) {

        String senderId = payload.getSenderId();
        String receiverId = payload.getReceiverId();

        // TODO need to remove it once the user registration feature is enabled
        Optional<User> optionalSender = userRepository.findById(senderId);
        Optional<User> optionalReceiver = userRepository.findById(receiverId);

        User sender = null;
        User receiver = null;

        if (optionalSender.isEmpty()) {
            sender = new User();
            sender.setUserId(payload.getSenderId());
            sender.setCreatedAt(LocalDateTime.now());
            sender.setLastSeen(LocalDateTime.now());
            sender = userRepository.save(sender);
            log.info("New User created with userId : {}", senderId);
        } else {
            sender = optionalSender.get();
        }

        if (optionalReceiver.isEmpty()) {
            receiver = new User();
            receiver.setUserId(payload.getReceiverId());
            receiver.setCreatedAt(LocalDateTime.now());
            receiver.setLastSeen(LocalDateTime.now());
            receiver = userRepository.save(receiver);
            log.info("New User created with userId : {}", receiverId);
        } else {
            receiver = optionalReceiver.get();
        }

        // get chat
        String key = senderId.compareTo(receiverId) < 0 ? senderId + "_" + receiverId : receiverId + "_" + senderId;

        User finalSender = sender;
        User finalReceiver = receiver;
        Chat chat = chatRepository.findByChatKey(key).orElseGet(() -> createNewChat(key, Set.of(finalSender, finalReceiver)));

        int nextSequenceId = chat.getLastSequenceId() + 1;
        chat.setLastSequenceId(nextSequenceId);

        Message message = new Message();
        message.setContent(payload.getContent());
        message.setCreatedAt(LocalDateTime.now());
        message.setSender(sender);
        message.setChat(chat);
        message.setSequenceId(nextSequenceId);
        message.setStatus(MessageStatus.SENT);
        messageRepository.save(message);

        ChatParticipant receiverParticipant = chatParticipantRepository.findByChatAndUser(chat, sender);
        receiverParticipant.setUnreadCount(receiverParticipant.getUnreadCount() + 1);
        chatParticipantRepository.save(receiverParticipant);

        // try instant delivery of message of user is active in one of the session
        if (onlineUserService.isUserOnline(receiverId))
            messageDeliveryService.deliverMessage(receiverId, MESSAGE_DESTINATION, convertMessage(message));

    }

    private Chat createNewChat(String chatKey, Set<User> users) {
        try {
            Chat newChat = new Chat();
            newChat.setChatKey(chatKey);
            newChat.setCreatedAt(LocalDateTime.now());
            newChat.setLastSequenceId(0);
            Chat chat = chatRepository.save(newChat);
            chat.setParticipants(createParticipants(chat, users));
            chat = chatRepository.save(newChat);
            log.info("New chat created with chatKey as {}", chat);
            return chat;
        } catch (Exception e) {
            return chatRepository.findByChatKey(chatKey).orElseThrow();
        }
    }

    private Set<ChatParticipant> createParticipants(Chat chat, Set<User> users) {
        Set<ChatParticipant> chatParticipants = new HashSet<>();

        for (User user : users) {
            ChatParticipant chatParticipant = new ChatParticipant();
            chatParticipant.setUser(user);
            chatParticipant.setUnreadCount(0);
            chatParticipant.setChat(chat);
            chatParticipants.add(chatParticipant);
        }
        return chatParticipants;
    }

    @Transactional
    public void updateStatus(List<MessageAcknowledgement> ackList, String currentUser) {

        List<Message> messageList = messageRepository.findAllById(ackList.stream().map(MessageAcknowledgement::getMessageId).toList());
        List<Message> updatedMessages = new ArrayList<>();

        Map<String, Message> map = messageList.stream().collect(Collectors.toMap(Message::getMessageId, m -> m));

        Map<String, List<MessageAcknowledgement>> senderMap = new HashMap<>();

        for (MessageAcknowledgement ack : ackList) {
            Message message = map.get(ack.getMessageId());
            if (message == null) continue;

            // check so that no malicious sender sends the ack
            boolean isParticipant = message.getChat().getParticipants().stream().anyMatch(cp -> cp.getUser().getUserId().equals(currentUser));

            if (!isParticipant || message.getSender().getUserId().equals(currentUser) || message.getStatus().equals(ack.getStatus()))
                continue;

            if (isValidTransition(message.getStatus(), ack.getStatus())) {
                log.info("Received ACK status for message with messageId : {} and ack status {}", message.getMessageId(), ack.getStatus());

                // marking all the messages as read for particular chat_participant once the status READ is received
                if (ack.getStatus().equals(MessageStatus.READ)) {
                    ChatParticipant chatParticipant = chatParticipantRepository.findByChatAndUser_UserId(message.getChat(), currentUser);
                    chatParticipant.setUnreadCount(0);
                    chatParticipantRepository.save(chatParticipant);
                }

                message.setStatus(ack.getStatus());
                updatedMessages.add(message);
                senderMap.computeIfAbsent(message.getSender().getUserId(), _ -> new ArrayList<>()).add(new MessageAcknowledgement(message.getMessageId(), message.getStatus(), message.getSequenceId()));
            }
        }
        messageRepository.saveAll(updatedMessages);

        // trying delivery of ACK to the sender after updating status
        for (Map.Entry<String, List<MessageAcknowledgement>> entry : senderMap.entrySet()) {
            List<MessageAcknowledgement> list = entry.getValue();
            list.sort(Comparator.comparingInt(MessageAcknowledgement::getSequenceId));
            list.forEach(m -> messageDeliveryService.deliverAck(entry.getKey(), ACK_DESTINATION, m));
        }
    }

    public void processPendingMessage(String receiverId) {

        log.info("Triggering pending message for user: {}", receiverId);
        List<Message> pendingMessageList = fetchPendingMessage(receiverId);
        // sort so that message that is sent first will reach first.
        pendingMessageList.sort(Comparator.comparingInt(Message::getSequenceId));

        for (Message message : pendingMessageList) {
            messageDeliveryService.deliverMessage(receiverId, MESSAGE_DESTINATION, convertMessage(message));
        }
    }

    // fetch all the PENDING message for the last one week of the user
    public List<Message> fetchPendingMessage(String receiverId) {

        log.info("Fetching the pending messages for user : {}", receiverId);
        LocalDateTime localDateTime = LocalDateTime.now().minusWeeks(1);
        List<Message> list = messageRepository.findPendingMessages(
                receiverId, MessageStatus.SENT, localDateTime);
        log.info("Pending messages count : {}", list.size());
        return list;
    }

    private boolean isValidTransition(MessageStatus prevStatus, MessageStatus nextStatus) {
        return prevStatus == MessageStatus.SENT && nextStatus == MessageStatus.DELIVERED || prevStatus == MessageStatus.DELIVERED && nextStatus == MessageStatus.READ;
    }

    private MessagePayload convertMessage(Message message) {
        MessagePayload messagePayload = new MessagePayload();
        messagePayload.setContent(message.getContent());
        messagePayload.setSequenceId(message.getSequenceId());
        messagePayload.setSenderId(message.getSender().getUserId());
        return messagePayload;
    }

    public void sendTyping(String senderId, TypingPayload typingPayload) {
        TypingPayload typingPayload1 = new TypingPayload(senderId, typingPayload.getReceiverId(), typingPayload.isTyping());
        messageDeliveryService.sendTyping(typingPayload1.getReceiverId(), TYPING_DESTINATION, typingPayload1);
    }
}
