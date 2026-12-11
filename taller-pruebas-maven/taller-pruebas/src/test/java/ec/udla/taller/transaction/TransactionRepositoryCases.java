package ec.udla.taller.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
abstract class TransactionRepositoryCases {
    private static final Instant FROM = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-02-01T00:00:00Z");

    @Autowired
    private TransactionRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void includesTheStartExcludesTheEndAndSortsByDateThenId() {
        persist(TO);
        Long middle = persist(FROM.plusSeconds(300));
        Long first = persist(FROM);
        Long second = persist(FROM);
        persist(FROM.minusSeconds(1));
        persist(TO.plusSeconds(1));
        entityManager.flush();
        entityManager.clear();

        var result = repository
                .findByOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAtAscIdAsc(FROM, TO);

        assertThat(result).extracting(Transaction::getId).containsExactly(first, second, middle);
    }

    @Test
    void returnsAnEmptyResultForAnEmptyRange() {
        persist(FROM);
        entityManager.flush();
        entityManager.clear();

        assertThat(repository
                .findByOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAtAscIdAsc(FROM, FROM))
                .isEmpty();
    }

    private Long persist(Instant occurredAt) {
        return entityManager.persist(new Transaction(occurredAt, new BigDecimal("12.50"))).getId();
    }
}
