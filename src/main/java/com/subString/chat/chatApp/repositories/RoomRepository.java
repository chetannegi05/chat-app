package com.subString.chat.chatApp.repositories;

import com.subString.chat.chatApp.controllers.RoomController;
import com.subString.chat.chatApp.entities.Room;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RoomRepository extends MongoRepository<Room, String>
{
    Room findByRoomId(String roomId);
}
