package br.com.powerranking.rating;

import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

interface PlayerPowerRatingRepository
        extends JpaRepository<PlayerPowerRating, Long>, JpaSpecificationExecutor<PlayerPowerRating> {

    @Override
    @EntityGraph(attributePaths = {"player", "team"})
    Page<PlayerPowerRating> findAll(Specification<PlayerPowerRating> specification, Pageable pageable);

    /** Ratings do jogador, começando pela temporada e pela execução mais recentes. */
    @Query("""
            select p from PlayerPowerRating p
            join fetch p.team
            join fetch p.run r
            join fetch r.formula
            join fetch r.season s
            join fetch s.competition
            where p.player.id = :playerId and (:seasonId is null or s.id = :seasonId)
            order by s.year desc, r.calculatedAt desc, r.id desc
            """)
    List<PlayerPowerRating> findByPlayer(Long playerId, Long seasonId, Limit limit);

    /**
     * Média dos ratings do elenco, ponderada pelos minutos que cada jogador atuou pelo time. Só entram
     * times que disputam alguma das ligas consideradas: seleções e convidados de copas ficam de fora.
     */
    @Query("""
            select new br.com.powerranking.rating.TeamRatingRow(
                t, sum(p.rating * s.stats.minutes) / sum(s.stats.minutes), count(distinct p.id))
            from PlayerSeasonStatistics s
            join s.team t
            join PlayerPowerRating p on p.player = s.player
            where s.season.id in :seasonIds and p.run.id = :runId
              and exists (
                select 1 from PlayerSeasonStatistics l
                where l.team = t and l.season.id in :seasonIds and l.season.competition.type = LEAGUE)
            group by t
            order by 2 desc, t.name
            """)
    List<TeamRatingRow> rankTeams(Collection<Long> seasonIds, Long runId);
}
