package aguilar.itch.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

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
import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Eventos;
import aguilar.itch.model.Inscripcion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.IEventosService;
import aguilar.itch.service.IInscripcionService;
import aguilar.itch.service.IUsuarioService;

@Controller
@RequestMapping("/inscripciones")
public class InscripcionController {

	@Autowired
	private IInscripcionService inscripcionService;

	@Autowired
	private IEventosService eventosService;

	@Autowired
	private IUsuarioService usuarioService;

	@Autowired
	private agendaRepository repoAgenda;

	@Autowired
	private AutenticacionRepository repoAuth;

	private boolean tieneRol(String rol) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(rol));
	}

	private Usuario obtenerUsuarioActual() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated()) {
			return null;
		}
		return repoAuth.findByUsernameIgnoreCase(auth.getName()).map(Autenticacion::getUsuario).orElse(null);
	}

	private List<Inscripcion> filtrarInscripcionesPorRol(List<Inscripcion> base) {
		if (tieneRol("ADMINISTRADOR") || tieneRol("ORGANIZADOR")) {
			return base;
		}

		Usuario yo = obtenerUsuarioActual();
		if (yo == null || yo.getId() == null) {
			return List.of();
		}
		return base.stream().filter(i -> i.getUsuario() != null && yo.getId().equals(i.getUsuario().getId()))
				.collect(Collectors.toList());
	}

	@GetMapping("/listaInscripciones")
	public String mostrarLista(Model model) {
		List<Inscripcion> lista = filtrarInscripcionesPorRol(inscripcionService.buscarTodas());
		model.addAttribute("listaInscripciones", lista);
		return "inscripciones/listaInscripciones";
	}

	@GetMapping("/nuevaInscripcion")
	public String mostrarFormulario(Model model, RedirectAttributes attributes) {
		boolean esGestor = tieneRol("ADMINISTRADOR") || tieneRol("ORGANIZADOR");
		boolean esEstudiante = tieneRol("ESTUDIANTE");

		if (!esGestor && !esEstudiante) {
			attributes.addFlashAttribute("msgError",
					"Solo los estudiantes pueden auto-inscribirse; docentes e invitados deben solicitar inscripción.");
			return "redirect:/inscripciones/listaInscripciones";
		}

		Inscripcion inscripcion = new Inscripcion();
		Usuario yo = obtenerUsuarioActual();

		if (esEstudiante && yo != null) {
			inscripcion.setUsuario(yo);
			model.addAttribute("estudiantes", List.of(yo));
			model.addAttribute("soloAutoInscripcion", true);
		} else {
			List<Usuario> participantes = usuarioService.buscarActivos().stream()
					.filter(u -> u.getTipoUsuario() != null
							&& List.of("ESTUDIANTE", "INVITADO", "DOCENTE").contains(u.getTipoUsuario().getNombre()))
					.collect(Collectors.toList());
			model.addAttribute("estudiantes", participantes);
			model.addAttribute("soloAutoInscripcion", false);
		}

		model.addAttribute("inscripcion", inscripcion);
		model.addAttribute("eventos", obtenerEventosDisponiblesParaInscripcion());
		return "inscripciones/nuevaInscripcion";
	}

	@PostMapping("/guardar")
	public String guardarInscripcion(Inscripcion inscripcion, RedirectAttributes attributes) {
		boolean esGestor = tieneRol("ADMINISTRADOR") || tieneRol("ORGANIZADOR");
		boolean esEstudiante = tieneRol("ESTUDIANTE");

		if (!esGestor && !esEstudiante) {
			attributes.addFlashAttribute("msgError", "No tienes permiso para registrar inscripciones.");
			return "redirect:/inscripciones/listaInscripciones";
		}

		if (esEstudiante) {
			Usuario yo = obtenerUsuarioActual();
			if (yo != null) {
				inscripcion.setUsuario(yo);
			}
		} else if (inscripcion.getUsuario() != null && inscripcion.getUsuario().getId() != null) {
			Usuario usuarioCompleto = usuarioService.buscarPorId(inscripcion.getUsuario().getId());
			inscripcion.setUsuario(usuarioCompleto);
		}

		String resultado = inscripcionService.registrarInscripcion(inscripcion);

		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else if (resultado.startsWith("ESPERA:")) {
			attributes.addFlashAttribute("msgWarning", resultado.replace("ESPERA: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}

		return "redirect:/inscripciones/listaInscripciones";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable("id") Integer idInscripcion, Model model, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "Solo el Organizador o Administrador puede editar inscripciones.");
			return "redirect:/inscripciones/listaInscripciones";
		}
		Inscripcion inscripcion = inscripcionService.buscarPorId(idInscripcion);
		model.addAttribute("inscripcion", inscripcion);
		model.addAttribute("eventos", obtenerEventosDisponiblesParaInscripcion());
		model.addAttribute("estudiantes", usuarioService.buscarActivos());
		model.addAttribute("soloAutoInscripcion", false);
		return "inscripciones/nuevaInscripcion";
	}

	private List<Eventos> obtenerEventosDisponiblesParaInscripcion() {
		List<Agenda> agendasVigentes = repoAgenda.findByFechaFinGreaterThanEqualAndEventoEstadoNotIn(LocalDate.now(),
				List.of("CANCELADO", "FINALIZADO"));
		return agendasVigentes.stream().map(Agenda::getEvento).distinct().toList();
	}

	@GetMapping("/cancelar/{id}")
	public String cancelar(@PathVariable("id") Integer idInscripcion, RedirectAttributes attributes) {
		Inscripcion ins = inscripcionService.buscarPorId(idInscripcion);
		Usuario yo = obtenerUsuarioActual();
		boolean esGestor = tieneRol("ADMINISTRADOR") || tieneRol("ORGANIZADOR");
		boolean esMia = ins != null && yo != null && ins.getUsuario() != null
				&& yo.getId().equals(ins.getUsuario().getId());

		if (!esGestor && !esMia) {
			attributes.addFlashAttribute("msgError", "No puedes cancelar la inscripción de otro participante.");
			return "redirect:/inscripciones/listaInscripciones";
		}

		String resultado = inscripcionService.cancelarInscripcion(idInscripcion);
		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado);
		}
		return "redirect:/inscripciones/listaInscripciones";
	}

	@GetMapping("/detalle/{id}")
	public String verDetalle(@PathVariable("id") Integer idInscripcion, Model model) {
		Inscripcion inscripcion = inscripcionService.buscarPorId(idInscripcion);
		model.addAttribute("inscripcion", inscripcion);
		model.addAttribute("estudiantes", usuarioService.buscarActivos());
		return "inscripciones/detalleInscripcion";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer idInscripcion, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "No tienes permisos para eliminar inscripciones.");
			return "redirect:/inscripciones/listaInscripciones";
		}
		try {
			inscripcionService.eliminar(idInscripcion);
			attributes.addFlashAttribute("msg", "El registro de inscripción fue eliminado correctamente.");
		} catch (DataIntegrityViolationException e) {
			attributes.addFlashAttribute("msgError",
					"Error: No se puede eliminar porque existen asistencias o códigos QR asociados.");
		}
		return "redirect:/inscripciones/listaInscripciones";
	}

	@GetMapping("/buscar")
	public String buscar(@RequestParam(name = "query", required = false) String query,
			@RequestParam(name = "estado", required = false) String estado, Model model) {

		List<Inscripcion> resultados;

		if (estado != null && !estado.isEmpty()) {
			resultados = inscripcionService.buscarPorEstado(estado);
		} else if (query != null && !query.trim().isEmpty()) {
			resultados = inscripcionService.buscarPorTexto(query.trim());
		} else {
			resultados = inscripcionService.buscarTodas();
		}

		model.addAttribute("listaInscripciones", filtrarInscripcionesPorRol(resultados));
		return "inscripciones/listaInscripciones";
	}

	// Enviar solicitud de inscripción
	@PostMapping("/solicitar")
	public String solicitarInscripcion(@RequestParam("eventoId") Integer eventoId, RedirectAttributes attributes) {
		if (!tieneRol("INVITADO") && !tieneRol("DOCENTE")) {
			attributes.addFlashAttribute("msgError",
					"Esta opción es exclusiva para usuarios con rol Invitado o Docente.");
			return "redirect:/inicio";
		}

		Usuario yo = obtenerUsuarioActual();
		if (yo == null || yo.getId() == null) {
			return "redirect:/login";
		}

		String resultado = inscripcionService.solicitarInscripcion(eventoId, yo.getId());
		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}
		return "redirect:/inicio";
	}

	// Apartado de solicitudes pendientes para ADMINISTRADOR y ORGANIZADOR
	@GetMapping("/solicitudes")
	public String verSolicitudesPendientes(Model model, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "No tienes permisos para gestionar solicitudes de inscripción.");
			return "redirect:/inicio";
		}
		List<Inscripcion> pendientes = inscripcionService.buscarPorEstado("SOLICITUD");
		model.addAttribute("solicitudes", pendientes);
		return "inscripciones/solicitudesInscripcion";
	}

	@PostMapping("/aprobar/{id}")
	public String aprobarSolicitud(@PathVariable("id") Integer idInscripcion, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "No tienes permisos para aprobar solicitudes.");
			return "redirect:/inicio";
		}
		String resultado = inscripcionService.aprobarSolicitud(idInscripcion);
		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}
		return "redirect:/inscripciones/solicitudes";
	}

	@PostMapping("/rechazar/{id}")
	public String rechazarSolicitud(@PathVariable("id") Integer idInscripcion, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "No tienes permisos para rechazar solicitudes.");
			return "redirect:/inicio";
		}
		String resultado = inscripcionService.rechazarSolicitud(idInscripcion);
		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}
		return "redirect:/inscripciones/solicitudes";
	}
}