package com.example.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

@Getter
@Setter
public class UrlRequestDto {

    @NotBlank(message = "Long URL cannot be empty")
    @URL(message = "Invalid URL format")
    private String longUrl;

    private String customAlias;

    private LocalDateTime expiryDate;
}
