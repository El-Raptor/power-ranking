package br.com.powerranking.collection;

import java.time.Instant;

public record CollectionSummary(
        CollectionResource resource, long collected, long failed, Instant lastCollectedAt, Instant nextCollectionAt) {
}
