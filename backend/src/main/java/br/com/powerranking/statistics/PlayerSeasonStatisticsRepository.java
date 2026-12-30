package br.com.powerranking.statistics;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface PlayerSeasonStatisticsRepository extends JpaRepository<PlayerSeasonStatistics, Long> {

    @EntityGraph(attributePaths = {"player", "team", "season"})
    List<PlayerSeasonStatistics> findBySeasonIdInOrderById(Collection<Long> seasonIds);

    @EntityGraph(attributePaths = {"player", "team"})
    List<PlayerSeasonStatistics> findBySeasonIdAndTeamId(Long seasonId, Long teamId);

    @EntityGraph(attributePaths = {"team", "season.competition"})
    List<PlayerSeasonStatistics> findBySeasonIdInAndPlayerIdOrderById(Collection<Long> seasonIds, Long playerId);

    @Modifying
    @Query("delete from PlayerSeasonStatistics s where s.season.id = :seasonId")
    void deleteBySeason(Long seasonId);
}
