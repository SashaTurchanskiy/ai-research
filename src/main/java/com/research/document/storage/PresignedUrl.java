package com.research.document.storage;

import java.time.Instant;

public record PresignedUrl(

        String url,
        Instant expiredAt
) {
}
