package aguilar.itch.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Clima;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.IClimaService;
import aguilar.itch.service.IEspacioService;
import aguilar.itch.service.IEventosService;

@Controller
@RequestMapping("/clima")
public class ClimaController {

	@Autowired
	private IClimaService climaService;

	@Autowired
	private IEventosService eventosService;

	@Autowired
	private IEspacioService espacioService;

	@Autowired
	private agendaRepository repoAgenda;

	// Visible para todos
	@GetMapping("/listaClima")
	public String mostrarClima(Model model) {
		model.addAttribute("listaClimas", climaService.buscarTodos());
		model.addAttribute("eventos", eventosService.buscarTodos());
		model.addAttribute("espacios", espacioService.buscarTodos());
		return "clima/listaClima";
	}

	// Consultar API meteorológica para un evento
	@PostMapping("/consultar")
	public String consultarClima(@RequestParam("eventoId") Integer eventoId,
			@RequestParam(name = "ciudad", defaultValue = "Chilpancingo, Guerrero") String ciudad,
			@RequestParam(name = "latitud", defaultValue = "17.5506") Double latitud,
			@RequestParam(name = "longitud", defaultValue = "-99.5058") Double longitud,
			RedirectAttributes attributes) {

		Clima consulta = climaService.consultarPronosticoEvento(eventoId, ciudad, latitud, longitud);
		if (consulta == null) {
			attributes.addFlashAttribute("msgError", "No se pudo consultar el clima para el evento seleccionado.");
		} else if (Boolean.TRUE.equals(consulta.getAlertaRiesgo())) {
			attributes.addFlashAttribute("msgAlerta", "Evento en riesgo por condiciones meteorológicas ("
					+ consulta.getProbabilidadLluvia() + "% prob. de lluvia). El organizador debe tomar una decisión.");
		} else {
			attributes.addFlashAttribute("msg",
					"Pronóstico consultado correctamente: " + consulta.getCondicionClimatica() + " ("
							+ consulta.getTemperatura() + " °C). Sin riesgo meteorológico.");
		}
		return "redirect:/clima/listaClima";
	}

	// Decisión del Organizador o Administrador ante un evento en riesgo
	@PostMapping("/decision")
	public String procesarDecision(@RequestParam("climaId") Integer climaId, @RequestParam("decision") String decision,
			@RequestParam(name = "nuevoEspacioId", required = false) Integer nuevoEspacioId,
			RedirectAttributes attributes) {

		String resultado = climaService.tomarDecisionRiesgo(climaId, decision, nuevoEspacioId);

		if ("REDIRECT_AGENDA".equals(resultado)) {
			Clima clima = climaService.buscarPorId(climaId);
			Agenda agenda = repoAgenda.findFirstByEventoIdOrderByFechaInicioAscHoraInicioAsc(clima.getEvento().getId());
			attributes.addFlashAttribute("msg",
					"El evento pasó a estado REPROGRAMADO. Actualiza aquí la nueva fecha y horario para notificar a los inscritos.");
			if (agenda != null) {
				return "redirect:/agenda/editar/" + agenda.getId();
			}
			return "redirect:/agenda/nuevaAgenda";
		}

		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}
		return "redirect:/clima/listaClima";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer idClima, RedirectAttributes attributes) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		boolean tienePermiso = auth != null && auth.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ADMINISTRADOR") || a.getAuthority().equals("ORGANIZADOR"));

		if (!tienePermiso) {
			attributes.addFlashAttribute("msgError", "No tienes permisos para eliminar registros meteorológicos.");
			return "redirect:/clima/listaClima";
		}

		climaService.eliminar(idClima);
		attributes.addFlashAttribute("msg", "Registro meteorológico eliminado correctamente.");
		return "redirect:/clima/listaClima";
	}
}