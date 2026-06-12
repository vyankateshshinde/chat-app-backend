package com.substring.chat.controllers;

import com.substring.chat.entities.Message;
import com.substring.chat.entities.Room;
import com.substring.chat.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/rooms")

public class RoomController {

    private final RoomRepository roomRepository;

    // ✅ CREATE ROOM (FIXED CLEAN VERSION)
    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody String roomId) {

        try {
            roomId = roomId.replace("\"", "").trim();

            if (roomId.isEmpty()) {
                return ResponseEntity.badRequest().body("RoomId is required");
            }

            if (roomRepository.findByRoomId(roomId).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Room already exists");
            }

            Room room = new Room();
            room.setRoomId(roomId);

            Room saved = roomRepository.save(room);

            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Server error: " + e.getMessage());
        }
    }

    // ✅ JOIN ROOM
    @GetMapping("/{roomId}")
    public ResponseEntity<?> joinRoom(@PathVariable String roomId) {

        return roomRepository.findByRoomId(roomId.trim())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("Room not found")
                );
    }

    // ✅ GET MESSAGES
    @GetMapping("/{roomId}/messages")
    public ResponseEntity<List<Message>> getMessages(@PathVariable String roomId) {

        return roomRepository.findByRoomId(roomId.trim())
                .map(room -> ResponseEntity.ok(room.getMessages()))
                .orElseGet(() -> ResponseEntity.ok(Collections.emptyList()));
    }
}