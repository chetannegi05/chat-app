package com.subString.chat.chatApp.controllers;


import com.subString.chat.chatApp.config.AppConstants;
import com.subString.chat.chatApp.entities.Message;
import com.subString.chat.chatApp.entities.Room;
import com.subString.chat.chatApp.payload.MessageRequest;
import com.subString.chat.chatApp.repositories.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@CrossOrigin(AppConstants.FRONT_END_BASE_URL)
public class ChatController {
    @Autowired
    private RoomRepository roomRepository;

//    public ChatController(RoomRepository roomRepository) {
//        this.roomRepository = roomRepository;
//    }

    //for sending and receiving messages
    @MessageMapping("/sendMessage/{roomId}")
    @SendTo("/topic/room/{roomId}")
    public Message sendMessage(
            @DestinationVariable String roomId,
            @RequestBody MessageRequest request
            ) throws Exception {
        Room room = roomRepository.findByRoomId(request.getRoomId());

        Message message = new Message();
        message.setContent(request.getContent());
        message.setSender(request.getSender());

        if(room != null){
            room.getMessages().add(message);
            roomRepository.save(room);
        }

        else{
            throw new RuntimeException("Room not found");
        }

        return message;
    }
}
