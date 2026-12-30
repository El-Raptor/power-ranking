package br.com.powerranking.match;

import br.com.powerranking.provider.DataSource;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FootballMatchRepository extends JpaRepository<FootballMatch, Long> {

    Optional<FootballMatch> findBySourceAndExternalId(DataSource source, long externalId);

    List<FootballMatch> findBySeasonIdAndStatusOrderByKickoffAtAscIdAsc(Long seasonId, MatchStatus status);

    List<FootballMatch> findBySeasonIdInAndStatus(Collection<Long> seasonIds, MatchStatus status);

    long countBySeasonIdAndStatus(Long seasonId, MatchStatus status);

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam"})
    Page<FootballMatch> findBySeasonIdInOrderByKickoffAtDescIdDesc(Collection<Long> seasonIds, Pageable pageable);
}
