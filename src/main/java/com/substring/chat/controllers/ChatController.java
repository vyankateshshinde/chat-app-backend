package com.substring.chat.controllers;

import com.substring.chat.entities.Message;
import com.substring.chat.entities.Room;
import com.substring.chat.payload.MessageRequest;
import com.substring.chat.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final RoomRepository roomRepository;

    // SEND + BROADCAST MESSAGE
    @MessageMapping("/sendMessage/{roomId}")
    @SendTo("/topic/room/{roomId}")
    public Message sendMessage(
            @DestinationVariable String roomId,
            @Payload MessageRequest request
    ) {

        // ✅ FIX: use path variable instead of request.roomId
        Room room = roomRepository.findByRoomId(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found: " + roomId));

        // ✅ create message
        Message message = new Message();
        message.setSender(request.getSender());
        message.setContent(request.getContent());

        // ✅ consistent timestamp (frontend compatible)
        message.setTimeStamp(Instant.now().toEpochMilli());

        // ✅ save message in room
        room.getMessages().add(message);
        roomRepository.save(room);

        return message;
    }
}