package com.harborline.carelink.common;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageQueryTest {

    @Test
    void acceptsCommaSeparatedSortSplitBySpring() {
        PageQuery query = PageQuery.of(0, 20, List.of("family", "asc"), Set.of("family", "_lastUpdated"));
        assertEquals(List.of("family,asc"), query.sort());
        assertEquals(List.of("family"), query.fhirSort("_lastUpdated"));
    }

    @Test
    void keepsAlreadyJoinedSort() {
        PageQuery query = PageQuery.of(0, 20, List.of("family,desc"), Set.of("family"));
        assertEquals(List.of("-family"), query.fhirSort("_lastUpdated"));
    }
}
