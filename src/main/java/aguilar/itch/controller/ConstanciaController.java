package aguilar.itch.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Constancia;
import aguilar.itch.model.Eventos;
import aguilar.itch.model.Inscripcion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;
import aguilar.itch.repositorio.InscripcionRepository;
import aguilar.itch.repositorio.eventoRepository;
import aguilar.itch.service.IConstanciaService;

@Controller
@RequestMapping("/constancias")
public class ConstanciaController {

	@Autowired
	private IConstanciaService constanciaService;

	@Autowired
	private AutenticacionRepository repoAuth;

	@Autowired
	private InscripcionRepository repoInscripciones;

	@Autowired
	private eventoRepository repoEventos;

	private Usuario obtenerUsuarioLogueado() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated())
			return null;
		return repoAuth.findByUsernameIgnoreCase(auth.getName()).map(Autenticacion::getUsuario).orElse(null);
	}

	private boolean esOrganizadorOAdmin() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ADMINISTRADOR") || a.getAuthority().equals("ORGANIZADOR"));
	}

	@GetMapping("/listaConstancias")
	public String mostrarConstancias(Model model) {
		Usuario usuarioActual = obtenerUsuarioLogueado();
		boolean esGestor = esOrganizadorOAdmin();

		model.addAttribute("esGestor", esGestor);
		model.addAttribute("eventos", repoEventos.findAll());

		// Evaluar inscripciones del usuario logueado mediante su ID de Usuario
		var misElegibles = new ArrayList<>();
		if (usuarioActual != null && usuarioActual.getId() != null) {
			Map<Integer, Eventos> eventosInscritosUnicos = new LinkedHashMap<>();

			for (Inscripcion ins : repoInscripciones.findAll()) {
				if (ins.getUsuario() != null && usuarioActual.getId().equals(ins.getUsuario().getId())
						&& ins.getEvento() != null && !"CANCELADO".equalsIgnoreCase(ins.getEstado())) {
					eventosInscritosUnicos.put(ins.getEvento().getId(), ins.getEvento());
				}
			}

			for (Eventos ev : eventosInscritosUnicos.values()) {
				Map<String, Object> fila = new HashMap<>(
						constanciaService.evaluarElegibilidad(usuarioActual.getId(), ev.getId()));
				fila.put("evento", ev);
				fila.put("usuario", usuarioActual);
				misElegibles.add(fila);
			}
		}

		model.addAttribute("misElegibles", misElegibles);
		model.addAttribute("listaConstancias", esGestor ? constanciaService.buscarTodas()
				: (usuarioActual != null ? constanciaService.buscarPorUsuario(usuarioActual.getId()) : List.of()));

		return "constancias/listaConstancias";
	}

	// El organizador o admin configura si el evento exige 100%, 90% u 80% de asistencia
	@PostMapping("/configurarPorcentaje")
	public String configurarPorcentaje(@RequestParam("eventoId") Integer eventoId,
			@RequestParam("porcentaje") Integer porcentaje, RedirectAttributes attributes) {

		if (!esOrganizadorOAdmin()) {
			attributes.addFlashAttribute("msgError", "No tienes permisos para configurar porcentajes.");
			return "redirect:/constancias/listaConstancias";
		}

		if (!List.of(80, 90, 100).contains(porcentaje)) {
			attributes.addFlashAttribute("msgError", "El porcentaje permitido debe ser 100%, 90% u 80%.");
			return "redirect:/constancias/listaConstancias";
		}

		Eventos evento = repoEventos.findById(eventoId).orElse(null);
		if (evento != null) {
			evento.setPorcentajeAsistenciaMinimo(porcentaje);
			repoEventos.save(evento);
			attributes.addFlashAttribute("msg", "Se estableció el " + porcentaje
					+ "% de asistencia mínima para constancias en '" + evento.getTitulo() + "'.");
		}
		return "redirect:/constancias/listaConstancias";
	}

 	@GetMapping("/pdf/{eventoId}")
	public ResponseEntity<byte[]> generarPdf(@PathVariable("eventoId") Integer eventoId,
			@RequestParam(name = "usuarioId", required = false) Integer usuarioIdParam,
			@RequestParam(name = "descargar", defaultValue = "true") boolean descargar) throws Exception {

		Usuario usuarioObjetivo = (esOrganizadorOAdmin() && usuarioIdParam != null)
				? repoAuth.findAll().stream().map(Autenticacion::getUsuario)
						.filter(u -> u.getId().equals(usuarioIdParam)).findFirst().orElse(obtenerUsuarioLogueado())
				: obtenerUsuarioLogueado();

		if (usuarioObjetivo == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		Constancia constancia = constanciaService.emitirSiCumple(usuarioObjetivo.getId(), eventoId);
		if (constancia == null) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}

		byte[] pdfBytes = constanciaService.generarPdfBytes(constancia);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PDF);
		String disposicion = descargar ? "attachment" : "inline";
		headers.add(HttpHeaders.CONTENT_DISPOSITION,
				disposicion + "; filename=Constancia_" + usuarioObjetivo.getNumeroControl() + ".pdf");

		return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
	}
}