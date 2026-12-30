package br.com.powerranking.statistics;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface PlayerMatchStatisticsRepository extends JpaRepository<PlayerMatchStatistics, Long> {

    @Query("""
            select s from PlayerMatchStatistics s
            join fetch s.team
            join fetch s.match m
            join fetch m.homeTeam
            join fetch m.awayTeam
            where s.player.id = :playerId and m.season.id in :seasonIds
            order by m.kickoffAt, m.id
            """)
    List<PlayerMatchStatistics> findByPlayerAndSeasons(Long playerId, Collection<Long> seasonIds);

    @Query("""
            select s from PlayerMatchStatistics s
            join fetch s.team
            join fetch s.player
            where s.match.season.id = :seasonId
            order by s.id
            """)
    List<PlayerMatchStatistics> findBySeason(Long seasonId);

    @Query("select count(distinct s.match) from PlayerMatchStatistics s where s.match.season.id = :seasonId")
    long countMatchesWithStatistics(Long seasonId);

    @Modifying
    @Query("delete from PlayerMatchStatistics s where s.match.id = :matchId")
    void deleteByMatch(Long matchId);
}
