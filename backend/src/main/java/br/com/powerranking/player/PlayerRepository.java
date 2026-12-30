package br.com.powerranking.player;

import br.com.powerranking.provider.DataSource;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findBySourceAndExternalIdIn(DataSource source, Collection<Long> externalIds);

    @Query("""
            select p from Player p
            where p.id in (select s.player.id from PlayerSeasonStatistics s where s.team.id = :teamId)
            order by p.name
            """)
    List<Player> findByTeam(Long teamId);

    @Query("""
            select p from Player p
            where p.id in (
                select s.player.id from PlayerSeasonStatistics s
                where s.team.id = :teamId and s.season.id = :seasonId)
            order by p.name
            """)
    List<Player> findByTeamAndSeason(Long teamId, Long seasonId);
}
