package r5a05.tp;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchsRepository extends JpaRepository<Matchs, Integer> {
    List<Matchs> findByEquipeIdEquipe(Integer idEquipe);
    List<Matchs> findByEquipeIdEquipeOrderByDateHeureMatch(Integer idEquipe);
}