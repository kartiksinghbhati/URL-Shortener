package com.example.urlshortener.service;

import org.springframework.stereotype.Service;

@Service
public class Base62Encoder {

    private static final String ALLOWED_STRING = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final char[] ALLOWED_CHARACTERS = ALLOWED_STRING.toCharArray();
    private static final int BASE = ALLOWED_CHARACTERS.length;

    public String encode(long id) {
        if (id == 0) {
            return String.valueOf(ALLOWED_CHARACTERS[0]);
        }
        
        StringBuilder encodedString = new StringBuilder();
        while (id > 0) {
            encodedString.append(ALLOWED_CHARACTERS[(int) (id % BASE)]);
            id = id / BASE;
        }

        return encodedString.reverse().toString();
    }

    public long decode(String str) {
        long id = 0;
        char[] characters = str.toCharArray();
        int length = characters.length;
        
        for (int i = 0; i < length; i++) {
            id += (long) (ALLOWED_STRING.indexOf(characters[i]) * Math.pow(BASE, length - i - 1));
        }
        return id;
    }
}
