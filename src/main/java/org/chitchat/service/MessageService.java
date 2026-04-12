package org.chitchat.service;

import lombok.extern.slf4j.Slf4j;
import org.chitchat.model.*;
import org.chitchat.repository.ChatRepository;
import org.chitchat.repository.MessageRepository;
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


    @Transactional
    public void processMessage(MessagePayload payload) {
        Message message = convertMessage(payload);
        message.setCreatedAt(LocalDateTime.now());

        String key = payload.getSenderId().compareTo(payload.getReceiverId()) < 0 ?
                payload.getSenderId() + "_" + payload.getReceiverId() :
                payload.getReceiverId() + "_" + payload.getSenderId();

        Chat chat = chatRepository.findByChatKey(key).orElseGet(() -> createNewChat(key));
        int nextSequenceId = chat.getLastSequenceId() + 1;

        chat.setLastSequenceId(nextSequenceId);
        message.setChat(chat);
        message.setSequenceId(nextSequenceId);
        message.setStatus(MessageStatus.SENT);
        messageRepository.save(message);

        if (onlineUserService.isUserOnline(message.getReceiverId())) {
            messageDeliveryService.deliverMessage(message.getReceiverId(), MESSAGE_DESTINATION, convertMessage(message));
            message.setStatus(MessageStatus.DELIVERED);
        }
    }

    private Chat createNewChat(String chatKey) {

        try {
            Chat newChat = new Chat();
            newChat.setChatKey(chatKey);
            newChat.setTimeStamp(LocalDateTime.now());
            newChat.setLastSequenceId(0);
            return chatRepository.save(newChat);
        } catch (Exception e) {
            return chatRepository.findByChatKey(chatKey).orElseThrow();
        }
    }

    @Transactional
    public void updateStatus(List<MessageAcknowledgement> ackList, String currentUser) {

        List<Message> messageList = messageRepository.findAllById(ackList.stream().map(MessageAcknowledgement::getMessageId).toList());
        List<Message> updatedMessages = new ArrayList<>();

        Map<String, Message> map = messageList.stream().collect(Collectors.toMap(Message::getMessageId, m -> m));

        Map<String, List<MessageAcknowledgement>> senderMap = new HashMap<>();

        for (MessageAcknowledgement ack : ackList) {
            Message message = map.get(ack.getMessageId());

            if (message == null || !message.getReceiverId().equals(currentUser)) continue;

            if (isValidTransition(message.getStatus(), ack.getStatus())) {
                message.setStatus(ack.getStatus());
                updatedMessages.add(message);

                senderMap.putIfAbsent(message.getSenderId(), new ArrayList<>());
                senderMap.get(message.getSenderId()).add(new MessageAcknowledgement(message.getMessageId(), message.getStatus()));
            }
        }
        messageRepository.saveAll(updatedMessages);

        for (Map.Entry<String, List<MessageAcknowledgement>> entry : senderMap.entrySet()) {
            List<MessageAcknowledgement> list = entry.getValue();
            list.forEach(m -> messageDeliveryService.deliverAck(entry.getKey(), ACK_DESTINATION, m));
        }
    }

    public void processPendingMessage(String receiverId) {

        log.info("Triggering pending message for user: {}", receiverId);
        List<Message> pendingMessageList = fetchPendingMessage(receiverId);
        // sort so that message that is sent first will reach first.
        pendingMessageList.sort(Comparator.comparingInt(Message::getSequenceId));
        List<Message> updatedList = new ArrayList<>();

        if (!onlineUserService.isUserOnline(receiverId)) return;

        for (Message message : pendingMessageList) {
            log.info("Delivering pending message to user : {} with content : {}", receiverId, message.toString());
            messageDeliveryService.deliverMessage(receiverId, MESSAGE_DESTINATION, convertMessage(message));
            message.setStatus(MessageStatus.DELIVERED);
            updatedList.add(message);
        }
        messageRepository.saveAll(updatedList);
    }

    // fetch all the PENDING message for the last one week of the user
    public List<Message> fetchPendingMessage(String receiverId) {

        log.info("Fetching the pending messages for user : {}", receiverId);
        LocalDateTime localDateTime = LocalDateTime.now().minusWeeks(1);
        List<Message> list = messageRepository.findByReceiverIdAndStatusAndCreatedAtAfter(
                receiverId, MessageStatus.SENT, localDateTime);
        log.info("Pending messages count : {}", list.size());
        return list;
    }

    private boolean isValidTransition(MessageStatus prevStatus, MessageStatus nextStatus) {
        return prevStatus == MessageStatus.SENT && nextStatus == MessageStatus.DELIVERED || prevStatus == MessageStatus.DELIVERED && nextStatus == MessageStatus.READ;
    }

    private Message convertMessage(MessagePayload payload) {
        Message message = new Message();
        message.setContent(payload.getContent());
        message.setSenderId(payload.getSenderId());
        message.setReceiverId(payload.getReceiverId());
        return message;
    }

    private MessagePayload convertMessage(Message message) {
        MessagePayload messagePayload = new MessagePayload();
        messagePayload.setContent(message.getContent());
        messagePayload.setSequenceId(message.getSequenceId());
        messagePayload.setSenderId(message.getSenderId());
        messagePayload.setReceiverId(message.getReceiverId());
        return messagePayload;
    }

    public void sendTyping(String senderId, TypingPayload typingPayload) {
        TypingPayload typingPayload1 = new TypingPayload(senderId, typingPayload.getReceiverId(), typingPayload.isTyping());
        messageDeliveryService.sendTyping(typingPayload1.getReceiverId(), TYPING_DESTINATION, typingPayload1);
    }
}
