package com.tender.agent.framework.core.response;

import java.util.List;
import java.util.Objects;

/**
 * Represents a standard paged response payload.
 *
 * @param records the current page records
 * @param total the total matched records
 * @param pageNo the current page number
 * @param pageSize the current page size
 * @param <T> the record type
 */
public record PageResult<T>(List<T> records, long total, int pageNo, int pageSize) {

    /**
     * Creates a page result with an immutable copy of the supplied records.
     *
     * @param records the page records
     * @param total the total matched records
     * @param pageNo the current page number
     * @param pageSize the current page size
     * @return the created page result
     */
    public static <T> PageResult<T> of(List<T> records, long total, int pageNo, int pageSize) {
        Objects.requireNonNull(records, "records must not be null");
        return new PageResult<>(List.copyOf(records), total, pageNo, pageSize);
    }
}
