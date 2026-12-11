package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class PageRequestsTest {

    private static final Set<String> ALLOWED = Set.of("id", "name", "email");

    @Test
    void defaultsToDescendingIdForUnknownSort() {
        Pageable pageable = PageRequests.of(0, 20, "drop table", "desc", ALLOWED, "id");

        assertThat(pageable.getSort().getOrderFor("id").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void acceptsWhitelistedSortAndAscendingDirection() {
        Pageable pageable = PageRequests.of(2, 10, "name", "ASC", ALLOWED, "id");

        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        assertThat(pageable.getSort().getOrderFor("name").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void rejectsNegativePageIndex() {
        assertThatThrownBy(() -> PageRequests.of(-1, 20, "id", "desc", ALLOWED, "id"))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsOversizedPage() {
        assertThatThrownBy(() -> PageRequests.of(0, PageRequests.MAX_PAGE_SIZE + 1, "id", "desc", ALLOWED, "id"))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
