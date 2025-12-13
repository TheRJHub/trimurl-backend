package com.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.model.UrlMapping;
import com.repository.UrlRepository;

@Service
public class UrlService {

    private final UrlRepository repo;

    public UrlService(UrlRepository repo) {
        this.repo = repo;
    }

    public UrlMapping shortenUrl(String originalUrl, int expiryDays) {
        UrlMapping url = new UrlMapping();
        url.setOriginalUrl(originalUrl);
        url.setShortUrl(UUID.randomUUID().toString().substring(0, 6));
        url.setExpiryDate(LocalDateTime.now().plusDays(expiryDays));
        return repo.save(url);
    }

    public UrlMapping getOriginalUrl(String shortUrl) {
        UrlMapping url = repo.findByShortUrl(shortUrl)
                .orElseThrow(() -> new RuntimeException("Short URL not found"));

        if (url.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Short URL expired");
        }

        url.setClickCount(url.getClickCount() + 1);
        return repo.save(url);
    }
}
