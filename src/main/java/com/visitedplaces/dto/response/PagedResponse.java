package com.visitedplaces.dto.response;

import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Wrapper for paginated list responses.
 *
 * Responsibilities:
 * - Carries the list of items for the current page.
 * - Exposes pagination metadata (page number, size, total elements, total pages).
 *
 * Design decision: Built from a Spring Data Page object to avoid
 * manually constructing pagination metadata in every service.
 *
 * @param <T> the type of the items in the page
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagedResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;

    /**
     * Constructs a PagedResponse from a Spring Data Page.
     *
     * @param page the Spring Data Page object
     * @param <T>  the item type
     * @return a populated PagedResponse
     */
    public static <T> PagedResponse<T> from(Page<T> page) {
        return PagedResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
