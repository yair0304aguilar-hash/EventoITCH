package aguilar.itch.repositorio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import aguilar.itch.model.Agenda;

public interface agendaRepository extends JpaRepository<Agenda, Integer> {
	List<Agenda> findByEventoId(Integer eventoId);

	// Nombre del Evento o Espacio
	List<Agenda> findByEventoTituloContainingOrEspacioNombreContaining(String titulo, String nombre);

	// Buscar por fecha de inicio exacta
	List<Agenda> findByFechaInicio(LocalDate fechaInicio);

	// Buscar cualquier evento activo en esa fecha
	List<Agenda> findByFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(LocalDate fecha1, LocalDate fecha2);

	// Filtro por rango de fechas
	List<Agenda> findByFechaInicioBetween(LocalDate fechaInicio, LocalDate fechaFin);

	// Rango de horas
	List<Agenda> findByHoraInicioBetween(LocalTime horaInicio, LocalTime horaFin);

	// Prevención de traslapes / doble reserva de espacios 
	List<Agenda> findByEspacioIdAndEstadoDisponibilidadNotAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndHoraInicioLessThanAndHoraFinGreaterThan(
			Integer espacioId, String estadoExcluido, LocalDate fechaFin, LocalDate fechaInicio, LocalTime horaFin,
			LocalTime horaInicio);

	// Prevención de traslapes / doble reserva de espacios 
	List<Agenda> findByEspacioIdAndEstadoDisponibilidadNotAndIdNotAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndHoraInicioLessThanAndHoraFinGreaterThan(
			Integer espacioId, String estadoExcluido, Integer idExcluir, LocalDate fechaFin, LocalDate fechaInicio,
			LocalTime horaFin, LocalTime horaInicio);

	Agenda findFirstByEventoIdOrderByFechaFinDescHoraFinDesc(Integer eventoId);

	Agenda findFirstByEventoIdOrderByFechaInicioAscHoraInicioAsc(Integer eventoId);

	boolean existsByEventoId(Integer eventoId);

	// Se manda a traer las agendas vigentes
	List<Agenda> findByFechaFinGreaterThanEqualAndEventoEstadoNotIn(LocalDate fechaActual,
			List<String> estadosExcluidos);

	boolean existsByEventoIdAndFechaFinGreaterThanEqual(Integer eventoId, LocalDate fechaActual);

	List<Agenda> findByEventoIdAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(Integer eventoId,
			LocalDate fecha1, LocalDate fecha2);

}