package com.codewithmosh.store.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/admin")
class AdminController {
    @RequestMapping("/hello")
    public String sayHello  (){
        return "Hello Admin";
    }


}
