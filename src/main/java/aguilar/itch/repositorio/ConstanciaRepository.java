package aguilar.itch.repositorio;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Constancia;

public interface ConstanciaRepository extends JpaRepository<Constancia, Integer> {
	List<Constancia> findByEstudianteIdOrderByFechaEmisionDesc(Integer usuarioId);

	List<Constancia> findByEventoIdOrderByFechaEmisionDesc(Integer eventoId);

	Optional<Constancia> findByEstudianteIdAndEventoId(Integer usuarioId, Integer eventoId);

	Optional<Constancia> findByFolioUnico(String folioUnico);
}