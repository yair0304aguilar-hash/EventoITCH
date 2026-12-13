package aguilar.itch.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import aguilar.itch.model.Agenda;

public interface IAgendaService {
	List<Agenda> buscarTodas();

	Agenda buscarPorId(Integer idAgenda);

	void guardar(Agenda agenda);

	void eliminar(Integer idAgenda);

	List<Agenda> buscarPorFecha(LocalDate fecha);

	List<Agenda> buscarPorEventoOEspacio(String query);

	List<Agenda> buscarPorRangoFechas(LocalDate inicio, LocalDate fin);

	List<Agenda> buscarPorRangoHoras(LocalTime inicio, LocalTime fin);

	List<Agenda> buscarTraslapes(Integer espacioId, LocalDate fechaInicio, LocalDate fechaFin, LocalTime horaInicio,
			LocalTime horaFin, Integer idExcluir);

	Agenda findFirstByEventoIdOrderByFechaFinDescHoraFinDesc(Integer eventoId);
}