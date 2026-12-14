package org.snakeinc.api.player;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface PlayerRepository extends CrudRepository<Player, Long> {
    boolean existsByName(String name);
}
