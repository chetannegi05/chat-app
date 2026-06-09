package com.subString.chat.chatApp.controllers;

import com.subString.chat.chatApp.config.AppConstants;
import com.subString.chat.chatApp.entities.Message;
import com.subString.chat.chatApp.entities.Room;
import com.subString.chat.chatApp.repositories.RoomRepository;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.parser.Entity;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rooms")
@CrossOrigin(AppConstants.FRONT_END_BASE_URL)
public class RoomController //RoomController roomController = new RoomController(room);
{

    @Autowired
    private RoomRepository roomRepository;

//    public RoomController(RoomRepository roomRepository)
//    {
//        this.roomRepository = roomRepository;
//    }
    //create room
    @PostMapping//Not Idempotent
    public ResponseEntity<?> createRoom(@RequestBody String roomId)
    {
        if(roomRepository.findByRoomId(roomId) != null)
        {
            //room is already exists
            return ResponseEntity.badRequest()
                    .body("Room already exists!!");
        }

        //create newRoom
        Room room = new Room();
        room.setRoomId(roomId);
        roomRepository.save(room);
        Room savedRoom = roomRepository.save(room);
        return ResponseEntity.status(HttpStatus.CREATED).body(room);
    }




    //getRoom:join
    @GetMapping("/{roomId}") //Idempotent
    public ResponseEntity<?> joinRoom(  @PathVariable String roomId )
    {
        Room room = roomRepository.findByRoomId(roomId);
        if(room == null)
        {
            return ResponseEntity.badRequest()
                    .body("Room does not exists!!");
        }
        return ResponseEntity.ok(room);
    }


    //getMessagesOfTheRoom
    @GetMapping("/{roomId}/messages")
    public ResponseEntity<List<Message>> getMessages(
            @PathVariable String roomId,
            @RequestParam(value = "page",defaultValue = "0", required=false) int page,
            @RequestParam(value = "size" ,defaultValue = "20" ,required = false ) int size
    )
    {

        Room room = roomRepository.findByRoomId(roomId);
        if(room == null)
        {
            return ResponseEntity.badRequest()
                    .build();
        }
        //getMessage
        List<Message>messages  = room.getMessages();

        int start = Math.max(0, messages.size()-(page+1)*size);
        int end = Math.min(messages.size(), start + size);
        List<Message> paginatedMessages = messages.subList(start, end);

        return ResponseEntity.ok(paginatedMessages);
    }
}
