package br.com.powerranking.collection;

import br.com.powerranking.provider.DataSource;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** Registro da última e da próxima coleta de uma unidade. */
@Entity
class CollectionState {

    private static final int MAX_MESSAGE_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DataSource source;

    @Enumerated(EnumType.STRING)
    private CollectionResource resource;

    private String resourceKey;

    @Enumerated(EnumType.STRING)
    private CollectionStatus status;

    private Instant lastAttemptAt;
    private Instant lastSuccessAt;
    private Instant nextCollectionAt;
    private String message;

    protected CollectionState() {
    }

    CollectionState(CollectionUnit unit) {
        this.source = unit.source();
        this.resource = unit.resource();
        this.resourceKey = unit.key();
    }

    /** @param nextCollection nulo quando o dado é definitivo */
    void succeed(Instant now, Instant nextCollection) {
        status = CollectionStatus.SUCCESS;
        lastAttemptAt = now;
        lastSuccessAt = now;
        nextCollectionAt = nextCollection;
        message = null;
    }

    void fail(Instant now, String reason) {
        status = CollectionStatus.FAILED;
        lastAttemptAt = now;
        message = reason == null || reason.length() <= MAX_MESSAGE_LENGTH
                ? reason
                : reason.substring(0, MAX_MESSAGE_LENGTH);
    }

    boolean isDueAt(Instant now) {
        return status == CollectionStatus.FAILED
                || (nextCollectionAt != null && !nextCollectionAt.isAfter(now));
    }
}
