package com.snippet.gig.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${api.prefix}/ping")
public class PingController {
    @GetMapping("/check")
    public String ping() {
        return "OK";
    }
}
