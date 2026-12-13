package aguilar.itch.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import aguilar.itch.model.Eventos;

public interface eventoRepository extends JpaRepository<Eventos, Integer> {

	// Buscar por título del evento o por el nombre del espacio asignado
	List<Eventos> findByTituloContainingOrEspacioNombreContaining(String titulo, String nombre);

	@Query("SELECT DISTINCT a.evento FROM Agenda a WHERE a.evento.estado NOT IN ('CANCELADO', 'FINALIZADO')")
	List<Eventos> findEventosConAgendaActiva();
}