package aguilar.itch.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Eventos;
import aguilar.itch.model.TipoUsuario;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.IAutenticacionService;
import aguilar.itch.service.ICategoriaService;
import aguilar.itch.service.ITipoUsuarioService;
import aguilar.itch.service.IUsuarioService;
import aguilar.itch.util.UtileriaArchivos;

@Controller
public class HomeController {

	@Autowired
	private agendaRepository repoAgenda;

	@Autowired
	private ICategoriaService categoriaService;

	@Autowired
	private ITipoUsuarioService tipoUsuarioService;

	@Autowired
	private IUsuarioService usuarioService;

	@Autowired
	private IAutenticacionService autenticacionService;

	@Value("${app.upload.dir}")
	private String uploadDir;

	@GetMapping({ "/", "/inicio" })
	public String mostrarInicio(Model model) {
		LocalDate hoy = LocalDate.now();
		LocalTime ahora = LocalTime.now();

		List<Agenda> agendasVigentes = repoAgenda
				.findByFechaFinGreaterThanEqualAndEventoEstadoNotIn(hoy, List.of("CANCELADO", "FINALIZADO")).stream()
				.filter(ag -> ag.getFechaFin().isAfter(hoy) || (ag.getFechaFin().isEqual(hoy)
						&& (ag.getHoraFin() == null || !ahora.isAfter(ag.getHoraFin()))))
				.toList();

		List<Eventos> eventosVigentes = agendasVigentes.stream().map(Agenda::getEvento).distinct().toList();

		Map<Integer, Agenda> mapaAgendas = new HashMap<>();
		for (Agenda ag : agendasVigentes) {
			if (ag.getEvento() != null) {
				mapaAgendas.putIfAbsent(ag.getEvento().getId(), ag);
			}
		}

		model.addAttribute("eventosDestacados", eventosVigentes);
		model.addAttribute("mapaAgendas", mapaAgendas);
		model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
		return "inicio";
	}

	@GetMapping("/buscar")
	public String buscarInicio(@RequestParam(name = "query", required = false) String query,
			@RequestParam(name = "categoria", required = false) Integer categoriaId, Model model) {
		LocalDate hoy = LocalDate.now();
		LocalTime ahora = LocalTime.now();

		List<Agenda> agendasVigentes = repoAgenda
				.findByFechaFinGreaterThanEqualAndEventoEstadoNotIn(hoy, List.of("CANCELADO", "FINALIZADO")).stream()
				.filter(ag -> ag.getFechaFin().isAfter(hoy) || (ag.getFechaFin().isEqual(hoy)
						&& (ag.getHoraFin() == null || !ahora.isAfter(ag.getHoraFin()))))
				.toList();

		Map<Integer, Agenda> mapaAgendas = new HashMap<>();
		for (Agenda ag : agendasVigentes) {
			if (ag.getEvento() != null) {
				mapaAgendas.putIfAbsent(ag.getEvento().getId(), ag);
			}
		}

		List<Eventos> filtrados = agendasVigentes.stream().map(Agenda::getEvento).distinct()
				.filter(e -> query == null || query.trim().isEmpty()
						|| e.getTitulo().toLowerCase().contains(query.trim().toLowerCase())
						|| (e.getDescripcion() != null
								&& e.getDescripcion().toLowerCase().contains(query.trim().toLowerCase())))
				.filter(e -> categoriaId == null
						|| (e.getCategoria() != null && e.getCategoria().getId().equals(categoriaId)))
				.toList();

		model.addAttribute("eventosDestacados", filtrados);
		model.addAttribute("mapaAgendas", mapaAgendas);
		model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
		return "inicio";
	}

	@GetMapping("/login")
	public String mostrarLogin() {
		return "formLogin";
	}

	@GetMapping("/registrarse")
	public String mostrarRegistro(Model model) {
		model.addAttribute("usuario", new Usuario());
		return "registro";
	}

	@PostMapping("/guardarRegistro")
	public String guardarRegistro(Usuario usuario, @RequestParam("username") String username,
			@RequestParam("password") String password,
			@RequestParam(name = "archivoImagen", required = false) MultipartFile multiPart,
			RedirectAttributes attributes) {

		if (multiPart != null && !multiPart.isEmpty()) {
			String nombreImagen = UtileriaArchivos.guardarImagen(multiPart, uploadDir + "/usuarios/");
			if (nombreImagen != null) {
				usuario.setFotografia(nombreImagen);
			}
		}

		TipoUsuario rolInvitado = tipoUsuarioService.buscarPorNombre("INVITADO");
		if (rolInvitado == null) {
			attributes.addFlashAttribute("msgError", "El rol INVITADO no está configurado en el sistema.");
			return "redirect:/registrarse";
		}
		usuario.setTipoUsuario(rolInvitado);
		usuario.setEstado(1);

		String resUsuario = usuarioService.guardar(usuario);
		if (resUsuario.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resUsuario.replace("ERROR: ", ""));
			return "redirect:/registrarse";
		}

		String resAuth = autenticacionService.guardarCredenciales(usuario, username, password);
		if (resAuth.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resAuth.replace("ERROR: ", ""));
			return "redirect:/registrarse";
		}

		attributes.addFlashAttribute("msgRegistro",
				"Cuenta creada correctamente con perfil de Invitado. Ya puedes iniciar sesión.");
		return "redirect:/login";
	}
}