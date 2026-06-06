package com.codewithmosh.store.controllers;

import com.codewithmosh.store.entities.Message;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.repositories.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
class MessageController {
    private final UserRepository userRepository;

    MessageController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @RequestMapping("/hello")
    public Message sayHell(){
   return  new Message("Hello World");
    }



}
