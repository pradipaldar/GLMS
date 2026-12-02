
package com.glms.dto.scheme;

import java.util.List;

public class SchemeSearchResponse {

    private List<SchemeMasterResponse> records;
    private long totalElements;
    private int totalPages;
    private int page;
    private int size;

    public SchemeSearchResponse(
            List<SchemeMasterResponse> records,
            long totalElements,
            int page,
            int size) {

        this.records = records;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;

        this.totalPages = size > 0
                ? (int) Math.ceil((double) totalElements / size)
                : 0;
    }

    public List<SchemeMasterResponse> getRecords() {
        return records;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }
}
