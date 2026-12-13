package aguilar.itch.service.jpa;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import aguilar.itch.model.Agenda;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.IAgendaService;
import aguilar.itch.service.INotificacionService;

@Service
public class AgendaService implements IAgendaService {

	@Autowired
	private agendaRepository repoAgenda;

	@Autowired
	private INotificacionService notificacionService;

	@Override
	public List<Agenda> buscarTodas() {
		return repoAgenda.findAll();
	}

	@Override
	public Agenda buscarPorId(Integer idAgenda) {
		Optional<Agenda> optional = repoAgenda.findById(idAgenda);
		if (optional.isPresent()) {
			return optional.get();
		}
		return null;
	}

	@Override
	@Transactional
	public void guardar(Agenda agenda) {
		boolean esEdicion = (agenda.getId() != null);
		Agenda anterior = null;

		if (esEdicion) {
			Agenda db = buscarPorId(agenda.getId());
			if (db != null) {
				anterior = new Agenda();
				anterior.setFechaInicio(db.getFechaInicio());
				anterior.setFechaFin(db.getFechaFin());
				anterior.setHoraInicio(db.getHoraInicio());
				anterior.setHoraFin(db.getHoraFin());
				anterior.setEspacio(db.getEspacio());
			}
		}

		Agenda guardada = repoAgenda.save(agenda);

		if (esEdicion && anterior != null && guardada.getEvento() != null) {
			boolean cambioFecha = !Objects.equals(anterior.getFechaInicio(), guardada.getFechaInicio())
					|| !Objects.equals(anterior.getFechaFin(), guardada.getFechaFin());

			boolean cambioHora = !Objects.equals(anterior.getHoraInicio(), guardada.getHoraInicio())
					|| !Objects.equals(anterior.getHoraFin(), guardada.getHoraFin());

			Integer espAntId = (anterior.getEspacio() != null) ? anterior.getEspacio().getId() : null;
			Integer espNuevoId = (guardada.getEspacio() != null) ? guardada.getEspacio().getId() : null;
			boolean cambioEspacio = !Objects.equals(espAntId, espNuevoId);

			if (cambioFecha || cambioHora || cambioEspacio) {
				String mensaje = "Se actualizó la programación del evento. Nuevo horario: " + guardada.getFechaInicio()
						+ " de " + guardada.getHoraInicio() + " a " + guardada.getHoraFin() + ".";

				notificacionService.notificarInscritosEvento(guardada.getEvento().getId(),
						"Reprogramación de agenda: " + guardada.getEvento().getTitulo(), mensaje, "EMAIL");
			}
		}
	}

	@Override
	public void eliminar(Integer idAgenda) {
		repoAgenda.deleteById(idAgenda);
	}

	@Override
	public List<Agenda> buscarPorEventoOEspacio(String query) {
		return repoAgenda.findByEventoTituloContainingOrEspacioNombreContaining(query, query);
	}

	@Override
	public List<Agenda> buscarPorFecha(LocalDate fecha) {
		return repoAgenda.findByFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(fecha, fecha);
	}

	@Override
	public List<Agenda> buscarPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
		return repoAgenda.findByFechaInicioBetween(fechaInicio, fechaFin);
	}

	@Override
	public List<Agenda> buscarPorRangoHoras(LocalTime inicio, LocalTime fin) {
		return repoAgenda.findByHoraInicioBetween(inicio, fin);
	}

	@Override
	public List<Agenda> buscarTraslapes(Integer espacioId, LocalDate fechaInicio, LocalDate fechaFin,
			LocalTime horaInicio, LocalTime horaFin, Integer idExcluir) {
		if (idExcluir == null) {
			return repoAgenda
					.findByEspacioIdAndEstadoDisponibilidadNotAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndHoraInicioLessThanAndHoraFinGreaterThan(
							espacioId, "CANCELADO", fechaFin, fechaInicio, horaFin, horaInicio);
		} else {
			return repoAgenda
					.findByEspacioIdAndEstadoDisponibilidadNotAndIdNotAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndHoraInicioLessThanAndHoraFinGreaterThan(
							espacioId, "CANCELADO", idExcluir, fechaFin, fechaInicio, horaFin, horaInicio);
		}
	}

	@Override
	public Agenda findFirstByEventoIdOrderByFechaFinDescHoraFinDesc(Integer eventoId) {
		return repoAgenda.findFirstByEventoIdOrderByFechaFinDescHoraFinDesc(eventoId);
	}
}