package com.snippet.gig.controller;

import com.snippet.gig.response.ApiResponse;
import com.snippet.gig.service.calendar.ICalendarService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("${api.prefix}/calendar")
@Tag(name = "Calendar APIs")
public class CalendarController {
    private final ICalendarService calendarService;

    public CalendarController(ICalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @PostMapping("/private/token")
    public ResponseEntity<ApiResponse> createToken(Authentication authentication) {
        String token = calendarService.rotateCalendarToken(authentication.getName());
        return ResponseEntity.ok(new ApiResponse(
                "Calendar link generated. Anyone with this link can see your tasks.",
                Map.of("token", token)));
    }

    @GetMapping("/public/feed/{token}.ics")
    public ResponseEntity<String> feed(@PathVariable String token) throws IOException {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "text/calendar; charset=UTF-8")
                .body(calendarService.getCalendarFeedByToken(token));
    }

    @GetMapping("/private/download")
    public ResponseEntity<String> download(Authentication authentication) throws IOException {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "text/calendar; charset=UTF-8")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"calendar.ics\"")
                .body(calendarService.getCalendarFeed(authentication.getName()));
    }
}
