package aguilar.itch.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Notificacion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;
import aguilar.itch.service.IEventosService;
import aguilar.itch.service.INotificacionService;

@Controller
@RequestMapping("/notificaciones")
public class NotificacionController {

	@Autowired
	private INotificacionService notificacionService;

	@Autowired
	private IEventosService eventosService;

	@Autowired
	private AutenticacionRepository repoAuth;

	private boolean esGestor() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ADMINISTRADOR") || a.getAuthority().equals("ORGANIZADOR"));
	}

	private Usuario obtenerUsuarioActual() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated()) {
			return null;
		}
		return repoAuth.findByUsernameIgnoreCase(auth.getName()).map(Autenticacion::getUsuario).orElse(null);
	}

	private List<Notificacion> filtrarPorRol(List<Notificacion> base) {
		if (esGestor()) {
			return base;
		}
		Usuario yo = obtenerUsuarioActual();
		if (yo == null) {
			return List.of();
		}
		return base.stream()
				.filter(n -> n.getUsuario() != null && (n.getUsuario().equalsIgnoreCase(yo.getNombreCompleto())
						|| n.getUsuario().equalsIgnoreCase(yo.getNumeroControl())
						|| n.getUsuario().equalsIgnoreCase(yo.getEmail())))
				.collect(Collectors.toList());
	}

	@GetMapping("/listaNotificaciones")
	public String mostrarLista(Model model) {
		List<Notificacion> lista = filtrarPorRol(notificacionService.buscarTodas());
		boolean huboCambios = false;

		for (Notificacion n : lista) {
			if (!Boolean.TRUE.equals(n.getLeido())) {
				notificacionService.marcarComoLeida(n.getId());
				n.setLeido(true);
				huboCambios = true;
			}
		}

		model.addAttribute("listaNotificaciones", lista);
		model.addAttribute("noLeidas", 0L);
		if (huboCambios) {
			model.addAttribute("noLeidasGlobal", 0L);
		}
		return "notificaciones/listaNotificaciones";
	}

	@GetMapping("/nuevaNotificacion")
	public String mostrarFormulario(Model model, RedirectAttributes attributes) {
		if (!esGestor()) {
			attributes.addFlashAttribute("msgError", "Solo el Organizador o Administrador puede crear notificaciones.");
			return "redirect:/notificaciones/listaNotificaciones";
		}
		model.addAttribute("notificacion", new Notificacion());
		model.addAttribute("eventos", eventosService.buscarTodos());
		return "notificaciones/nuevaNotificacion";
	}

	@PostMapping("/guardar")
	public String guardar(Notificacion notificacion, RedirectAttributes attributes) {
		if (!esGestor()) {
			attributes.addFlashAttribute("msgError", "No tienes permiso para guardar notificaciones.");
			return "redirect:/notificaciones/listaNotificaciones";
		}
		String resultado = notificacionService.guardarNotificacion(notificacion);
		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}
		return "redirect:/notificaciones/listaNotificaciones";
	}

	@PostMapping("/alertaEvento")
	public String enviarAlertaEvento(@RequestParam("eventoId") Integer eventoId, @RequestParam("titulo") String titulo,
			@RequestParam("mensaje") String mensaje, @RequestParam("tipo") String tipo, RedirectAttributes attributes) {

		if (!esGestor()) {
			attributes.addFlashAttribute("msgError", "No tienes permiso para enviar alertas masivas.");
			return "redirect:/notificaciones/listaNotificaciones";
		}

		int total = notificacionService.notificarInscritosEvento(eventoId, titulo, mensaje, tipo);
		if (total > 0) {
			attributes.addFlashAttribute("msg", "Se enviaron " + total + " notificaciones a los inscritos del evento.");
		} else {
			attributes.addFlashAttribute("msgError", "El evento seleccionado no tiene estudiantes inscritos activos.");
		}
		return "redirect:/notificaciones/listaNotificaciones";
	}

	@PostMapping("/marcarTodasLeidas")
	@ResponseBody
	public String marcarTodasLeidas() {
		List<Notificacion> misNotificaciones = filtrarPorRol(notificacionService.buscarTodas());
		for (Notificacion n : misNotificaciones) {
			if (!Boolean.TRUE.equals(n.getLeido())) {
				notificacionService.marcarComoLeida(n.getId());
			}
		}
		return "OK";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable("id") Integer id, Model model, RedirectAttributes attributes) {
		if (!esGestor()) {
			attributes.addFlashAttribute("msgError", "No tienes permiso para editar notificaciones.");
			return "redirect:/notificaciones/listaNotificaciones";
		}
		Notificacion notificacion = notificacionService.buscarPorId(id);
		model.addAttribute("notificacion", notificacion);
		model.addAttribute("eventos", eventosService.buscarTodos());
		return "notificaciones/nuevaNotificacion";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer id, RedirectAttributes attributes) {
		if (!esGestor()) {
			attributes.addFlashAttribute("msgError", "No tienes permiso para eliminar notificaciones.");
			return "redirect:/notificaciones/listaNotificaciones";
		}
		notificacionService.eliminar(id);
		attributes.addFlashAttribute("msg", "La notificación fue eliminada correctamente.");
		return "redirect:/notificaciones/listaNotificaciones";
	}

	@GetMapping("/buscar")
	public String buscar(@RequestParam(name = "query", required = false) String query,
			@RequestParam(name = "tipo", required = false) String tipo, Model model) {

		List<Notificacion> resultados;
		if (tipo != null && !tipo.isEmpty()) {
			resultados = notificacionService.buscarPorTipo(tipo);
		} else if (query != null && !query.trim().isEmpty()) {
			resultados = notificacionService.buscarPorTexto(query.trim());
		} else {
			resultados = notificacionService.buscarTodas();
		}

		List<Notificacion> filtradas = filtrarPorRol(resultados);
		long noLeidas = filtradas.stream().filter(n -> !Boolean.TRUE.equals(n.getLeido())).count();

		model.addAttribute("listaNotificaciones", filtradas);
		model.addAttribute("noLeidas", noLeidas);
		return "notificaciones/listaNotificaciones";
	}
}