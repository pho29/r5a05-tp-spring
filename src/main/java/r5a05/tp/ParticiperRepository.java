package r5a05.tp;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticiperRepository extends JpaRepository<Participer, Integer> {
    List<Participer> findByMatchIdMatch(Integer idMatch);
    void deleteByMatchIdMatch(Integer idMatch);
}