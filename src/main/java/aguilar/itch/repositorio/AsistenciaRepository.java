package aguilar.itch.repositorio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import aguilar.itch.model.Asistencia;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

	boolean existsByInscripcionId(Integer inscripcionId);

	boolean existsByInscripcionIdAndFechaHoraEntradaBetween(Integer inscripcionId, LocalDateTime inicioDia,
			LocalDateTime finDia);

	Optional<Asistencia> findFirstByInscripcionIdAndFechaHoraEntradaBetween(Integer inscripcionId,
			LocalDateTime inicioDia, LocalDateTime finDia);

	List<Asistencia> findByUsuarioNombreContainingIgnoreCaseOrEventoTituloContainingIgnoreCase(String nombre,
			String titulo);

	List<Asistencia> findByMetodoValidacion(String metodoValidacion);

	List<Asistencia> findByEventoId(Integer eventoId);

	List<Asistencia> findAllByOrderByFechaHoraEntradaDesc();

	List<Asistencia> findByEventoIdOrderByFechaHoraEntradaDesc(Integer eventoId);

	List<Asistencia> findByFechaHoraEntradaBetweenOrderByFechaHoraEntradaDesc(LocalDateTime inicio, LocalDateTime fin);

	List<Asistencia> findByEventoIdAndFechaHoraEntradaBetweenOrderByFechaHoraEntradaDesc(Integer eventoId,
			LocalDateTime inicio, LocalDateTime fin);
}