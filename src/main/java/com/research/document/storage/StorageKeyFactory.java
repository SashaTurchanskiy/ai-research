package com.research.document.storage;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class StorageKeyFactory {

    private static final Pattern UNSAFE_CHARACTERS = Pattern.compile("[^a-zA-Z0-9._-]");
}
