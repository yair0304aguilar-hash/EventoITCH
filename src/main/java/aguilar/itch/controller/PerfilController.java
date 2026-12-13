package aguilar.itch.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;
import aguilar.itch.service.IUsuarioService;
import aguilar.itch.util.UtileriaArchivos;

@Controller
public class PerfilController {

	@Autowired
	private AutenticacionRepository repoAuth;

	@Autowired
	private IUsuarioService usuarioService;

	@GetMapping("/perfil")
	public String verPerfil(Model model) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
			return "redirect:/login";
		}

		Autenticacion autenticacion = repoAuth.findByUsernameIgnoreCase(auth.getName()).orElse(null);
		if (autenticacion == null || autenticacion.getUsuario() == null) {
			return "redirect:/";
		}

		model.addAttribute("usuario", autenticacion.getUsuario());
		model.addAttribute("auth", autenticacion);
		return "usuarios/miPerfil";
	}

	@PostMapping("/perfil/actualizarFoto")
	public String actualizarFoto(@RequestParam("archivoImagen") MultipartFile multiPart,
			RedirectAttributes attributes) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated()) {
			return "redirect:/login";
		}

		Autenticacion autenticacion = repoAuth.findByUsernameIgnoreCase(auth.getName()).orElse(null);
		if (autenticacion != null && autenticacion.getUsuario() != null && multiPart != null && !multiPart.isEmpty()) {
			Usuario u = autenticacion.getUsuario();
			String nombreImagen = UtileriaArchivos.guardarImagen(multiPart, "c:/EventoITCH/usuarios/");
			if (nombreImagen != null) {
				u.setFotografia(nombreImagen);
				usuarioService.guardar(u);
				attributes.addFlashAttribute("msg", "Fotografía de perfil actualizada correctamente.");
			}
		}
		return "redirect:/perfil";
	}
}