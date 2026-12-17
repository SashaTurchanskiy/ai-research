package com.research.document.storage;

import com.research.config.StorageProperties;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class StorageKeyFactory {

    private static final Pattern UNSAFE_CHARACTERS = Pattern.compile("[^a-zA-Z0-9._-]");

    private static final int MAX_FILENAME_LENGTH = 180;

    private final String keyPrefix;

    public StorageKeyFactory(StorageProperties storageProperties) {
        String prefix = storageProperties.keyPrefix();

        if (prefix == null || prefix.isBlank()){
            this.keyPrefix = "";
        }else
            this.keyPrefix = prefix.endsWith("/") ? prefix : prefix + "/";
    }

    public String documentPrefix(UUID workspaceId, UUID documentId){
        return keyPrefix
                + "w/"+ workspaceId
                + "/d/" + documentId
                + "/";
    }

    public String originalKey(UUID workspaceId, UUID documentId, String filename){
        return documentPrefix(workspaceId, documentId)
                + "original/"
                + sanitize(filename);

    }

    public String sanitize(String filename){
        if (filename == null || filename.isBlank()){
            return "file";
        }

        String cleaned = UNSAFE_CHARACTERS.matcher(filename).replaceAll("_");

        return cleaned.length() > MAX_FILENAME_LENGTH ? cleaned.substring(0, MAX_FILENAME_LENGTH) : cleaned;
    }

    //public String extractedKey()
}
