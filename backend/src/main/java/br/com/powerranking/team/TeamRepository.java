package br.com.powerranking.team;

import br.com.powerranking.provider.DataSource;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TeamRepository extends JpaRepository<Team, Long> {

    Optional<Team> findBySourceAndExternalId(DataSource source, long externalId);

    @Query("select t from Season s join s.teams t where s.id = :seasonId order by t.name")
    List<Team> findBySeason(Long seasonId);

    @Query("select distinct t from Season s join s.teams t where s.id in :seasonIds order by t.name")
    List<Team> findBySeasons(Collection<Long> seasonIds);
}
