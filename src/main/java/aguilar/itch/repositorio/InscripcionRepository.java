package aguilar.itch.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Inscripcion;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Integer> {
	List<Inscripcion> findByUsuarioNombreCompletoContainingIgnoreCase(String nombreCompleto);

	long countByEventoIdAndEstado(Integer eventoId, String estado);

	Inscripcion findFirstByEventoIdAndEstadoOrderByFechaInscripcionAscIdAsc(Integer eventoId, String estado);

	
	boolean existsByEventoIdAndUsuarioIdAndEstadoNot(Integer eventoId, Integer usuarioId, String estadoCancelado);

	List<Inscripcion> findByUsuarioNombreCompletoContainingIgnoreCaseOrEventoTituloContainingIgnoreCase(
			String nombreCompleto, String titulo);

	List<Inscripcion> findByEstado(String estado);

	List<Inscripcion> findByEventoId(Integer eventoId);

	boolean existsByEventoIdAndUsuarioIdAndEstadoIn(Integer eventoId, Integer usuarioId, List<String> estados);
}