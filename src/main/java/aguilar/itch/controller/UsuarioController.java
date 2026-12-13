package aguilar.itch.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Usuario;
import aguilar.itch.service.IAutenticacionService;
import aguilar.itch.service.ITipoUsuarioService;
import aguilar.itch.service.IUsuarioService;
import aguilar.itch.util.UtileriaArchivos;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

	@Autowired
	private IUsuarioService usuarioService;

	@Autowired
	private ITipoUsuarioService tipoUsuarioService;

	@Autowired
	private IAutenticacionService autenticacionService;

	@Value("${app.upload.dir}")
	private String uploadDir;

	@GetMapping("/listaUsuarios")
	public String mostrarLista(Model model) {
		model.addAttribute("listaUsuarios", usuarioService.buscarTodos());
		return "usuarios/listaUsuarios";
	}

	@GetMapping("/nuevoUsuario")
	public String mostrarFormulario(Model model) {
		model.addAttribute("usuario", new Usuario());
		model.addAttribute("tiposUsuario", tipoUsuarioService.buscarActivos());
		model.addAttribute("auth", new Autenticacion());
		return "usuarios/nuevoUsuario";
	}

	@PostMapping("/guardar")
	public String guardar(Usuario usuario, @RequestParam(name = "username", required = false) String username,
			@RequestParam(name = "password", required = false) String password,
			@RequestParam(name = "archivoImagen", required = false) MultipartFile archivoImagen,
			RedirectAttributes attributes) {

		if (usuario.getId() != null && (archivoImagen == null || archivoImagen.isEmpty())) {
			Usuario existente = usuarioService.buscarPorId(usuario.getId());
			if (existente != null && (usuario.getFotografia() == null || usuario.getFotografia().isEmpty())) {
				usuario.setFotografia(existente.getFotografia());
			}
		}

		if (archivoImagen != null && !archivoImagen.isEmpty()) {
			String nombreArchivo = UtileriaArchivos.guardarImagen(archivoImagen, uploadDir + "/usuarios/");
			if (nombreArchivo == null) {
				attributes.addFlashAttribute("msgError", "Error al subir la fotografía del usuario.");
				return "redirect:/usuarios/listaUsuarios";
			}
			usuario.setFotografia(nombreArchivo);
		}

		String resultado = usuarioService.guardar(usuario);
		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
			return "redirect:/usuarios/listaUsuarios";
		}

		if (username != null && !username.trim().isEmpty()) {
			String resAuth = autenticacionService.guardarCredenciales(usuario, username, password);
			if (resAuth.startsWith("ERROR:")) {
				attributes.addFlashAttribute("msgError", resAuth.replace("ERROR: ", ""));
				return "redirect:/usuarios/listaUsuarios";
			}
		}

		attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		return "redirect:/usuarios/listaUsuarios";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable("id") Integer id, Model model) {
		Usuario u = usuarioService.buscarPorId(id);
		Autenticacion auth = autenticacionService.buscarPorUsuarioId(id);
		model.addAttribute("usuario", u);
		model.addAttribute("tiposUsuario", tipoUsuarioService.buscarActivos());
		model.addAttribute("auth", auth != null ? auth : new Autenticacion());
		return "usuarios/nuevoUsuario";
	}

	@GetMapping("/detalle/{id}")
	public String detalle(@PathVariable("id") Integer id, Model model) {
		model.addAttribute("usuario", usuarioService.buscarPorId(id));
		model.addAttribute("auth", autenticacionService.buscarPorUsuarioId(id));
		return "usuarios/detalleUsuario";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer id, RedirectAttributes attributes) {
		usuarioService.eliminarLogico(id);
		attributes.addFlashAttribute("msg", "Usuario desactivado correctamente (estado = 0).");
		return "redirect:/usuarios/listaUsuarios";
	}

	@GetMapping("/buscar")
	public String buscar(@RequestParam(name = "query", required = false) String query, Model model) {
		if (query != null && !query.trim().isEmpty()) {
			model.addAttribute("listaUsuarios", usuarioService.buscarPorTexto(query.trim()));
		} else {
			model.addAttribute("listaUsuarios", usuarioService.buscarTodos());
		}
		return "usuarios/listaUsuarios";
	}
}