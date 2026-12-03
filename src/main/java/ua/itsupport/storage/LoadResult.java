package ua.itsupport.storage;

import java.util.List;

public record LoadResult<T>(
        int readCount,
        int addedCount,
        List<RejectedRecord> rejected
) {
    public record RejectedRecord(
            int recordNumber,
            String field,
            String message
    ) {}
}