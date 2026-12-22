package com.research.document.dto;

public record DocumentContentResponse(
        String content,
        int offset,
        int length,
        int totalLength
) {
}
