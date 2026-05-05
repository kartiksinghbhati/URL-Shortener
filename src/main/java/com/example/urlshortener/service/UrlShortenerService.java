package com.example.urlshortener.service;

import com.example.urlshortener.domain.UrlMapping;
import com.example.urlshortener.repository.UrlMappingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlShortenerService {

    private final UrlMappingRepository repository;
    private final Base62Encoder base62Encoder;

    @Transactional
    public UrlMapping shortenUrl(String longUrl, String customAlias, LocalDateTime expiryDate) {
        if (customAlias != null && !customAlias.isBlank()) {
            if (repository.existsByShortUrl(customAlias)) {
                throw new RuntimeException("Alias already exists");
            }
            UrlMapping mapping = new UrlMapping();
            mapping.setLongUrl(longUrl);
            mapping.setShortUrl(customAlias);
            mapping.setExpiryDate(expiryDate);
            return repository.save(mapping);
        }

        UrlMapping mapping = new UrlMapping();
        mapping.setLongUrl(longUrl);
        mapping.setExpiryDate(expiryDate);
        mapping.setShortUrl("temp"); // placeholder, need a better way if unique constraint is strict. Let's use a UUID or similar if we have concurrent saves, but since we will update it immediately, we might just set it to a temporary random string.
        mapping.setShortUrl(java.util.UUID.randomUUID().toString().substring(0, 10)); 
        UrlMapping saved = repository.save(mapping);

        String shortUrl = base62Encoder.encode(saved.getId());
        saved.setShortUrl(shortUrl);
        return repository.save(saved);
    }

    @Transactional
    public String getLongUrl(String shortUrl) {
        Optional<UrlMapping> mappingOpt = repository.findByShortUrl(shortUrl);
        if (mappingOpt.isEmpty()) {
            throw new RuntimeException("URL not found");
        }

        UrlMapping mapping = mappingOpt.get();

        if (mapping.getExpiryDate() != null && mapping.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("URL expired");
        }

        // Increment click count (Synchronously for phase 1)
        mapping.setClickCount(mapping.getClickCount() + 1);
        repository.save(mapping);

        return mapping.getLongUrl();
    }
}
