package br.com.powerranking.rating;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface RatingRunRepository extends JpaRepository<RatingRun, Long> {

    /** Execuções da temporada, da mais recente para a mais antiga. */
    @Query("""
            select r from RatingRun r join fetch r.formula f
            where r.season.id = :seasonId and (:version is null or f.version = :version)
            order by r.calculatedAt desc, r.id desc
            """)
    List<RatingRun> findLatest(Long seasonId, String version, Limit limit);
}
