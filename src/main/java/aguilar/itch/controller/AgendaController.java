package aguilar.itch.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Espacio;
import aguilar.itch.model.Eventos;
import aguilar.itch.service.IAgendaService;
import aguilar.itch.service.IEspacioService;
import aguilar.itch.service.IEventosService;

@Controller
@RequestMapping("/agenda")
public class AgendaController {

	@Autowired
	private IAgendaService agendaService;

	@Autowired
	private IEventosService eventosService;

	@Autowired
	private IEspacioService espacioService;

	private boolean esAdministrador() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMINISTRADOR"));
	}

	@GetMapping("/listaAgenda")
	public String mostrarTablaAgenda(Model model) {
		List<Agenda> listaA = agendaService.buscarTodas();
		model.addAttribute("listaAgendas", listaA);
		return "agenda/listaAgenda";
	}

	@GetMapping("/nuevaAgenda")
	public String mostrarRegistro(Model model) {
		Agenda agenda = new Agenda();
		agenda.setEstadoDisponibilidad("CONFIRMADO");
		model.addAttribute("agenda", agenda);

		model.addAttribute("eventos", eventosService.buscarTodos());
		model.addAttribute("espacios", espacioService.buscarTodos());

		return "agenda/nuevaAgenda";
	}

	@PostMapping("/guardar")
	public String guardarAgenda(Agenda agenda,
			@RequestParam(name = "excepcionFinSemana", required = false) Boolean excepcionFinSemana,
			RedirectAttributes attributes) {

		String rutaRetorno = (agenda.getId() != null) ? "redirect:/agenda/editar/" + agenda.getId()
				: "redirect:/agenda/nuevaAgenda";

		Eventos eventoSeleccionado = eventosService.buscarPorId(agenda.getEvento().getId());

		if (agenda.getEspacio() != null && agenda.getEspacio().getId() != null) {
			Espacio espacioElegido = espacioService.buscarPorId(agenda.getEspacio().getId());
			agenda.setEspacio(espacioElegido);
		} else if (eventoSeleccionado != null) {
			agenda.setEspacio(eventoSeleccionado.getEspacio());
		}

		// Validar que la hora de fin sea posterior a la de inicio
		if (agenda.getHoraFin() != null && agenda.getHoraInicio() != null
				&& !agenda.getHoraFin().isAfter(agenda.getHoraInicio())) {
			attributes.addFlashAttribute("msgError",
					"Error: La hora de finalización debe ser posterior a la hora de inicio.");
			return rutaRetorno;
		}

		// Validar fechas válidas
		LocalDate hoy = LocalDate.now();
		if (agenda.getFechaInicio().isBefore(hoy) || agenda.getFechaFin().isBefore(agenda.getFechaInicio())) {
			attributes.addFlashAttribute("msgError", "No se pueden agendar eventos en fechas pasadas.");
			return rutaRetorno;
		}
		if (agenda.getFechaInicio().equals(hoy) && agenda.getHoraInicio().isBefore(LocalTime.now())) {
			attributes.addFlashAttribute("msgError", "La hora de inicio no puede ser anterior a la hora actual.");
			return rutaRetorno;
		}

		// Restricción de sábados y domingos
		boolean esFinDeSemana = agenda.getFechaInicio().getDayOfWeek() == DayOfWeek.SATURDAY
				|| agenda.getFechaInicio().getDayOfWeek() == DayOfWeek.SUNDAY
				|| agenda.getFechaFin().getDayOfWeek() == DayOfWeek.SATURDAY
				|| agenda.getFechaFin().getDayOfWeek() == DayOfWeek.SUNDAY;

		if (esFinDeSemana && !(esAdministrador() && Boolean.TRUE.equals(excepcionFinSemana))) {
			attributes.addFlashAttribute("msgError",
					"No se agendan eventos en sábados y domingos (solo el Administrador puede habilitar una excepción para ese día).");
			return rutaRetorno;
		}

		if (eventoSeleccionado != null) {
			agenda.setEvento(eventoSeleccionado);
			if (!"CANCELADO".equals(agenda.getEstadoDisponibilidad()) && agenda.getEspacio() != null) {
				eventoSeleccionado.setEspacio(agenda.getEspacio());
				eventosService.guardar(eventoSeleccionado);
			}
		}
		// Validar traslape de espacio, fechas y horas
		if (!"CANCELADO".equals(agenda.getEstadoDisponibilidad())) {
			List<Agenda> conflictos = agendaService.buscarTraslapes(agenda.getEspacio().getId(),
					agenda.getFechaInicio(), agenda.getFechaFin(), agenda.getHoraInicio(), agenda.getHoraFin(),
					agenda.getId());

			if (!conflictos.isEmpty()) {
				Agenda choque = conflictos.get(0);
				attributes.addFlashAttribute("msgError",
						"Conflicto de horario: El espacio '" + agenda.getEspacio().getNombre()
								+ "' ya está reservado por el evento '" + choque.getEvento().getTitulo() + "' del "
								+ choque.getFechaInicio() + " al " + choque.getFechaFin() + " ("
								+ choque.getHoraInicio() + " - " + choque.getHoraFin()
								+ "). Puedes elegir otro espacio disponible.");
				return rutaRetorno;
			}
		}

		// Sincronizar el espacio actualizado en la tabla eventos
		if (eventoSeleccionado != null) {
			agenda.setEvento(eventoSeleccionado);
			if (!"CANCELADO".equals(agenda.getEstadoDisponibilidad()) && agenda.getEspacio() != null) {
				eventoSeleccionado.setEspacio(agenda.getEspacio());
				eventosService.guardar(eventoSeleccionado);
			}
		}

		agendaService.guardar(agenda);
		attributes.addFlashAttribute("msg", "Registro de agenda guardado correctamente.");
		return "redirect:/agenda/listaAgenda";
	}

	@GetMapping("/editar/{id}")
	public String editarA(@PathVariable("id") Integer idAgenda, Model model) {
		Agenda agenda = agendaService.buscarPorId(idAgenda);
		model.addAttribute("agenda", agenda);

		model.addAttribute("eventos", eventosService.buscarTodos());
		model.addAttribute("espacios", espacioService.buscarTodos());

		return "agenda/nuevaAgenda";
	}

	@GetMapping("/detalle/{idAgenda}")
	public String verDetalleAgenda(@PathVariable("idAgenda") Integer idAg, Model model) {
		Agenda agenda = agendaService.buscarPorId(idAg);
		model.addAttribute("agenda", agenda);
		return "agenda/detalleAgenda";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer idAgenda, RedirectAttributes attributes) {
		try {
			agendaService.eliminar(idAgenda);
			attributes.addFlashAttribute("msg", "El registro de la agenda fue eliminado correctamente.");
		} catch (DataIntegrityViolationException e) {
			attributes.addFlashAttribute("msgError",
					"Error: No se puede eliminar porque existen dependencias relacionadas.");
		}
		return "redirect:/agenda/listaAgenda";
	}

	@GetMapping("/buscar")
	public String buscarAgenda(@RequestParam(name = "query", required = false) String query,
			@RequestParam(name = "fechaInicio", required = false) LocalDate fechaInicio,
			@RequestParam(name = "fechaFin", required = false) LocalDate fechaFin,
			@RequestParam(name = "horaInicio", required = false) LocalTime horaInicio,
			@RequestParam(name = "horaFin", required = false) LocalTime horaFin, Model model) {

		List<Agenda> agendasEncontradas;

		if (fechaInicio != null && fechaFin != null) {
			agendasEncontradas = agendaService.buscarPorRangoFechas(fechaInicio, fechaFin);
		} else if (horaInicio != null && horaFin != null) {
			agendasEncontradas = agendaService.buscarPorRangoHoras(horaInicio, horaFin);
		} else if (query != null && !query.trim().isEmpty()) {
			try {
				LocalDate fechaQuery = LocalDate.parse(query);
				agendasEncontradas = agendaService.buscarPorFecha(fechaQuery);
			} catch (Exception e) {
				agendasEncontradas = agendaService.buscarPorEventoOEspacio(query);
			}
		} else {
			agendasEncontradas = agendaService.buscarTodas();
		}

		model.addAttribute("listaAgendas", agendasEncontradas);
		return "agenda/listaAgenda";
	}
}