package tr_server.tr_server.tr_webapi;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

final class Pageables {
    private Pageables() {
    }

    static Pageable withAllowedSorts(Pageable pageable, String... allowedProperties) {
        if (pageable == null || pageable.getSort().isUnsorted()) {
            return pageable;
        }

        Set<String> allowed = Arrays.stream(allowedProperties).collect(Collectors.toSet());
        List<Sort.Order> orders = pageable.getSort().stream()
                .filter(order -> allowed.contains(order.getProperty()))
                .toList();
        Sort sort = orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
