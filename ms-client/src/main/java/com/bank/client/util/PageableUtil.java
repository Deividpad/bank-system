package com.bank.client.util;

import com.bank.client.dto.request.PageRequestDTO;
import com.bank.client.exception.InvalidSortFieldException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Map;

public class PageableUtil {

    public static Pageable build(PageRequestDTO dto, Map<String, String> allowedFields) {
        if (!allowedFields.containsKey(dto.getSortBy()))
            throw new InvalidSortFieldException(dto.getSortBy());

        Sort sort = Sort.by(Sort.Direction.fromString(dto.getSortDirection()), allowedFields.get(dto.getSortBy()));
        return PageRequest.of(dto.getPage() - 1, dto.getSize(), sort);
    }

    public static void setDefaultSortBy(PageRequestDTO dto, String defaultField) {
        if (dto.getSortBy() == null || dto.getSortBy().isBlank())
            dto.setSortBy(defaultField);
    }
}