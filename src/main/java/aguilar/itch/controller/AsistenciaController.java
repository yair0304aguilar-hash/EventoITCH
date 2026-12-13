package aguilar.itch.controller;

import java.util.List;
import java.util.Map;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Asistencia;
import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Inscripcion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;
import aguilar.itch.repositorio.eventoRepository;
import aguilar.itch.service.IAsistenciaService;
import aguilar.itch.service.IInscripcionService;
import aguilar.itch.service.IReporteService;

@Controller
@RequestMapping("/asistencia")
public class AsistenciaController {

	@Autowired
	private IAsistenciaService asistenciaService;

	@Autowired
	private IInscripcionService inscripcionService;

	@Autowired
	private AutenticacionRepository repoAuth;

	@Autowired
	private IReporteService reporteService;

	@Autowired
	private eventoRepository repoEventos;
	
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

	private List<Asistencia> filtrarPorRol(List<Asistencia> base) {
		if (tieneRol("ADMINISTRADOR") || tieneRol("ORGANIZADOR")) {
			return base;
		}

		if (tieneRol("DOCENTE")) {
			// El docente puede buscar y ver asistencias de alumnos
			return base.stream()
					.filter(a -> a.getUsuario() == null || a.getUsuario().getTipoUsuario() == null
							|| "ESTUDIANTE".equalsIgnoreCase(a.getUsuario().getTipoUsuario().getNombre()))
					.collect(Collectors.toList());
		}

		// ESTUDIANTE o INVITADO: solo ve su propia asistencia
		Usuario yo = obtenerUsuarioActual();
		if (yo == null) {
			return List.of();
		}
		return base.stream()
				.filter(a -> (a.getUsuario() != null && a.getUsuario().getId().equals(yo.getId()))
						|| (a.getEstudiante() != null && (a.getEstudiante().equalsIgnoreCase(yo.getNombreCompleto())
								|| a.getEstudiante().equalsIgnoreCase(yo.getNumeroControl()))))
				.collect(Collectors.toList());
	}

	@GetMapping("/listaAsistencia")
	public String mostrarLista(Model model) {
		reporteService.sincronizarFaltasDeInscritos();
		model.addAttribute("listaAsistencias", filtrarPorRol(asistenciaService.buscarTodas()));
		return "asistencia/listaAsistencia";
	}

	@GetMapping("/nuevaAsistencia")
	public String mostrarFormulario(Model model) {
		Asistencia asistencia = new Asistencia();
		asistencia.setAsistio(true);
		asistencia.setMetodoValidacion("MANUAL");

		List<Inscripcion> inscritas = inscripcionService.buscarTodas().stream()
				.filter(i -> "INSCRITO".equals(i.getEstado())).collect(Collectors.toList());

		model.addAttribute("asistencia", asistencia);
		model.addAttribute("inscripciones", inscritas);
		return "asistencia/nuevaAsistencia";
	}

	@PostMapping("/guardar")
	public String guardar(Asistencia asistencia, RedirectAttributes attributes) {
		String resultado = asistenciaService.registrarAsistencia(asistencia);

		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}

		return "redirect:/asistencia/listaAsistencia";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable("id") Integer idAsistencia, Model model, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR")) {
			attributes.addFlashAttribute("msgError", "Solo el Administrador puede editar asistencias.");
			return "redirect:/asistencia/listaAsistencia";
		}
		Asistencia asistencia = asistenciaService.buscarPorId(idAsistencia);
		model.addAttribute("asistencia", asistencia);
		model.addAttribute("inscripciones", inscripcionService.buscarTodas());
		return "asistencia/nuevaAsistencia";
	}

	@GetMapping("/detalle/{id}")
	public String verDetalle(@PathVariable("id") Integer idAsistencia, Model model) {
		Asistencia asistencia = asistenciaService.buscarPorId(idAsistencia);
		model.addAttribute("asistencia", asistencia);
		return "asistencia/detalleAsistencia";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer idAsistencia, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR")) {
			attributes.addFlashAttribute("msgError", "Solo el Administrador puede eliminar asistencias.");
			return "redirect:/asistencia/listaAsistencia";
		}
		asistenciaService.eliminar(idAsistencia);
		attributes.addFlashAttribute("msg", "Registro de asistencia eliminado correctamente.");
		return "redirect:/asistencia/listaAsistencia";
	}

	private Map<String, List<Asistencia>> agruparPorEvento(List<Asistencia> lista) {
		Map<String, List<Asistencia>> agrupadas = new java.util.LinkedHashMap<>();
		for (Asistencia a : lista) {
			String tituloEvento = (a.getEvento() != null && a.getEvento().getTitulo() != null)
					? a.getEvento().getTitulo()
					: "Sin Evento Asignado";
			agrupadas.computeIfAbsent(tituloEvento, k -> new java.util.ArrayList<>()).add(a);
		}
		return agrupadas;
	}

	@GetMapping("/buscar")
	public String buscar(@RequestParam(name = "query", required = false) String query,
			@RequestParam(name = "eventoId", required = false) Integer eventoId,
			@RequestParam(name = "metodo", required = false) String metodo,
			@RequestParam(name = "estadoAsistencia", required = false) String estadoAsistencia, Model model) {

		List<Asistencia> resultados = asistenciaService.buscarTodas();

		if (eventoId != null) {
			resultados = resultados.stream()
					.filter(a -> a.getEvento() != null && eventoId.equals(a.getEvento().getId()))
					.collect(Collectors.toList());
		}
		if (metodo != null && !metodo.isEmpty()) {
			resultados = resultados.stream().filter(a -> metodo.equalsIgnoreCase(a.getMetodoValidacion()))
					.collect(Collectors.toList());
		}
		if ("SI".equalsIgnoreCase(estadoAsistencia)) {
			resultados = resultados.stream().filter(a -> Boolean.TRUE.equals(a.getAsistio()))
					.collect(Collectors.toList());
		} else if ("NO".equalsIgnoreCase(estadoAsistencia)) {
			resultados = resultados.stream().filter(a -> !Boolean.TRUE.equals(a.getAsistio()))
					.collect(Collectors.toList());
		}
		if (query != null && !query.trim().isEmpty()) {
			String q = query.trim().toLowerCase();
			resultados = resultados.stream().filter(a -> {
				String nombre = (a.getUsuario() != null && a.getUsuario().getNombreCompleto() != null)
						? a.getUsuario().getNombreCompleto().toLowerCase()
						: (a.getEstudiante() != null ? a.getEstudiante().toLowerCase() : "");
				String matricula = (a.getUsuario() != null && a.getUsuario().getNumeroControl() != null)
						? a.getUsuario().getNumeroControl().toLowerCase()
						: "";
				String titulo = (a.getEvento() != null && a.getEvento().getTitulo() != null)
						? a.getEvento().getTitulo().toLowerCase()
						: "";
				return nombre.contains(q) || matricula.contains(q) || titulo.contains(q);
			}).collect(Collectors.toList());
		}

		List<Asistencia> visibles = filtrarPorRol(resultados);
		model.addAttribute("listaAsistencias", visibles);
		model.addAttribute("asistenciasPorEvento", agruparPorEvento(visibles));
		model.addAttribute("eventos", repoEventos.findAll());
		model.addAttribute("querySeleccionada", query);
		model.addAttribute("eventoIdSeleccionado", eventoId);
		model.addAttribute("metodoSeleccionado", metodo);
		model.addAttribute("estadoSeleccionado", estadoAsistencia);
		return "asistencia/listaAsistencia";
	}
}