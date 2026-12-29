package com.harborline.carelink.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public record PageQuery(int page, int size, List<String> sort) {

    public static PageQuery of(Integer page, Integer size, List<String> sort, Set<String> allowedSort) {
        int resolvedPage = page == null ? 0 : page;
        int resolvedSize = size == null ? 20 : size;
        if (resolvedPage < 0) {
            throw ApiException.badRequest("page must be 0 or greater");
        }
        if (resolvedSize < 1 || resolvedSize > 100) {
            throw ApiException.badRequest("size must be between 1 and 100");
        }
        List<String> resolvedSort = normalizeSort(sort);
        for (String entry : resolvedSort) {
            String[] parts = entry.split(",", 2);
            String field = parts[0];
            String direction = parts.length == 2 ? parts[1].toLowerCase(Locale.ROOT) : "asc";
            if (!allowedSort.contains(field)) {
                throw ApiException.badRequest("Unknown sort field: " + field);
            }
            if (!direction.equals("asc") && !direction.equals("desc")) {
                throw ApiException.badRequest("Sort direction must be asc or desc");
            }
        }
        return new PageQuery(resolvedPage, resolvedSize, resolvedSort);
    }

    static List<String> normalizeSort(List<String> sort) {
        if (sort == null || sort.isEmpty()) {
            return List.of();
        }
        List<String> normalized = new ArrayList<>();
        for (int i = 0; i < sort.size(); i++) {
            String entry = sort.get(i);
            if (entry == null || entry.isBlank()) {
                continue;
            }
            if (!entry.contains(",") && i + 1 < sort.size()) {
                String direction = sort.get(i + 1);
                if (direction != null && (direction.equalsIgnoreCase("asc") || direction.equalsIgnoreCase("desc"))) {
                    normalized.add(entry + "," + direction.toLowerCase(Locale.ROOT));
                    i++;
                    continue;
                }
            }
            normalized.add(entry);
        }
        return List.copyOf(normalized);
    }

    public int offset() {
        return page * size;
    }

    public List<String> sortOrDefault(String fallback) {
        if (sort.isEmpty()) {
            return List.of(fallback);
        }
        return sort;
    }

    public List<String> fhirSort(String defaultField) {
        List<String> values = new ArrayList<>();
        for (String entry : sortOrDefault(defaultField + ",asc")) {
            String[] parts = entry.split(",", 2);
            String field = parts[0];
            boolean desc = parts.length == 2 && parts[1].equalsIgnoreCase("desc");
            values.add(desc ? "-" + field : field);
        }
        return values;
    }
}
