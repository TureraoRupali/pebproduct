package com.harborline.carelink.common;

import java.util.List;

public record PageMeta(int page, int size, long totalElements, int totalPages, List<String> sort) {
}
