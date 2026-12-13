package aguilar.itch.repositorio;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Clima;

public interface ClimaRepository extends JpaRepository<Clima, Integer> {
	List<Clima> findAllByOrderByFechaConsultaDesc();

	List<Clima> findByEventoIdOrderByFechaConsultaDesc(Integer eventoId);

	Optional<Clima> findFirstByEventoIdOrderByFechaConsultaDesc(Integer eventoId);
}