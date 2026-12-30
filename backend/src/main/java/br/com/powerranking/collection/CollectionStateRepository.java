package br.com.powerranking.collection;

import br.com.powerranking.provider.DataSource;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface CollectionStateRepository extends JpaRepository<CollectionState, Long> {

    Optional<CollectionState> findBySourceAndResourceAndResourceKey(
            DataSource source, CollectionResource resource, String resourceKey);

    @Query("""
            select new br.com.powerranking.collection.CollectionSummary(
                c.resource,
                sum(case when c.lastSuccessAt is not null then 1 else 0 end),
                sum(case when c.status = FAILED then 1 else 0 end),
                max(c.lastSuccessAt),
                min(c.nextCollectionAt))
            from CollectionState c
            where c.source = :source
              and (c.resourceKey = :seasonKey or c.resourceKey like concat(:seasonKey, ':%'))
            group by c.resource
            """)
    List<CollectionSummary> summarize(DataSource source, String seasonKey);
}
