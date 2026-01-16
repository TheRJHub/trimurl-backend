package com.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.UrlRequest;
import com.model.UrlMapping;
import com.service.UrlService;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class UrlController {

    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    // Create Short URL
    @PostMapping("/shorten")
    public UrlMapping shortenUrl(@RequestBody UrlRequest request) {
        return service.shortenUrl(
                request.getOriginalUrl(),
                request.getExpiryDays()
        );
    }

    // Redirect to Original URL
    @GetMapping("/{shortUrl}")
    public ResponseEntity<Void> redirect(@PathVariable String shortUrl) {
        String originalUrl = service.getOriginalUrl(shortUrl).getOriginalUrl();
        return ResponseEntity.status(302)
                .header("Location", originalUrl)
                .build();
    }
}
