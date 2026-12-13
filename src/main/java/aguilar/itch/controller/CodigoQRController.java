package aguilar.itch.controller;

import java.time.LocalDateTime;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.CodigoQR;
import aguilar.itch.model.Inscripcion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;
import aguilar.itch.repositorio.CodigoQRRepository;
import aguilar.itch.service.ICodigoQRService;
import aguilar.itch.service.IInscripcionService;
import aguilar.itch.service.jpa.AsistenciaService;

@Controller
@RequestMapping("/qr")
public class CodigoQRController {

	@Autowired
	private ICodigoQRService qrService;

	@Autowired
	private IInscripcionService inscripcionService;

	@Autowired
	private AutenticacionRepository repoAuth;

	@Autowired
	private CodigoQRRepository repoQR;

	@Autowired
	private AsistenciaService asistenciaService;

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

	private List<CodigoQR> filtrarQRPorRol(List<CodigoQR> base) {
		if (tieneRol("ADMINISTRADOR") || tieneRol("ORGANIZADOR")) {
			return base;
		}

		Usuario yo = obtenerUsuarioActual();
		if (yo == null || yo.getId() == null) {
			return List.of();
		}
		return base.stream().filter(q -> q.getInscripcion() != null && q.getInscripcion().getUsuario() != null
				&& yo.getId().equals(q.getInscripcion().getUsuario().getId())).collect(Collectors.toList());
	}

	@GetMapping("/listaQR")
	public String mostrarLista(Model model) {
		model.addAttribute("listaQR", filtrarQRPorRol(qrService.buscarTodos()));
		return "qr/listaQR";
	}

	@GetMapping("/nuevoQR")
	public String mostrarFormulario(Model model, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "Solo el Organizador o Administrador puede generar códigos QR.");
			return "redirect:/qr/listaQR";
		}

		CodigoQR qr = new CodigoQR();
		qr.setFechaExpiracion(LocalDateTime.now().plusDays(7));

		List<Inscripcion> inscritas = inscripcionService.buscarTodas().stream()
				.filter(i -> "INSCRITO".equals(i.getEstado())).collect(Collectors.toList());

		model.addAttribute("codigoQR", qr);
		model.addAttribute("inscripciones", inscritas);
		return "qr/nuevoQR";
	}

	@PostMapping("/guardar")
	public String guardar(CodigoQR codigoQR, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "No tienes permiso para generar códigos QR.");
			return "redirect:/qr/listaQR";
		}

		String resultado = qrService.generarQR(codigoQR);

		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}

		return "redirect:/qr/listaQR";
	}

	@PostMapping("/validar")
	public String validarQR(@RequestParam("codigoHash") String codigoHash, RedirectAttributes attributes) {
		CodigoQR qr = repoQR.findByCodigoHash(codigoHash.trim()).orElse(null);
		if (qr != null && qr.getInscripcion() != null && qr.getInscripcion().getEvento() != null) {
			String validacionHorario = asistenciaService
					.validarVentanaAsistencia(qr.getInscripcion().getEvento().getId(), tieneRol("ADMINISTRADOR"));
			if (!"OK".equals(validacionHorario)) {
				attributes.addFlashAttribute("msgError", validacionHorario.replace("ERROR: ", ""));
				return "redirect:/qr/listaQR";
			}
		}

		String resultado = qrService.validarYUsarQR(codigoHash);

		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}

		return "redirect:/qr/listaQR";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable("id") Integer idQR, Model model, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "No tienes permiso para editar códigos QR.");
			return "redirect:/qr/listaQR";
		}
		CodigoQR qr = qrService.buscarPorId(idQR);
		model.addAttribute("codigoQR", qr);
		model.addAttribute("inscripciones", inscripcionService.buscarTodas());
		return "qr/nuevoQR";
	}

	@GetMapping("/detalle/{id}")
	public String verDetalle(@PathVariable("id") Integer idQR, Model model) {
		CodigoQR qr = qrService.buscarPorId(idQR);
		model.addAttribute("codigoQR", qr);
		return "qr/detalleQR";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer idQR, RedirectAttributes attributes) {
		if (!tieneRol("ADMINISTRADOR") && !tieneRol("ORGANIZADOR")) {
			attributes.addFlashAttribute("msgError", "No tienes permiso para eliminar códigos QR.");
			return "redirect:/qr/listaQR";
		}
		qrService.eliminar(idQR);
		attributes.addFlashAttribute("msg", "Código QR eliminado correctamente.");
		return "redirect:/qr/listaQR";
	}

	@GetMapping("/buscar")
	public String buscar(@RequestParam(name = "query", required = false) String query,
			@RequestParam(name = "fueUsado", required = false) Boolean fueUsado, Model model) {

		List<CodigoQR> resultados;

		if (fueUsado != null) {
			resultados = qrService.buscarPorEstadoUso(fueUsado);
		} else if (query != null && !query.trim().isEmpty()) {
			resultados = qrService.buscarPorTexto(query.trim());
		} else {
			resultados = qrService.buscarTodos();
		}

		model.addAttribute("listaQR", filtrarQRPorRol(resultados));
		return "qr/listaQR";
	}
}