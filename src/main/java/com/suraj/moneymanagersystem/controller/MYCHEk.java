package com.suraj.moneymanagersystem.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MYCHEk {

    @GetMapping("/hello")
    public String check(){
        return "i am suraj giri";
    }

}
