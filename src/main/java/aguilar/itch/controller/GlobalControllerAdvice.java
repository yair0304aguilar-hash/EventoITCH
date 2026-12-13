package aguilar.itch.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;

@ControllerAdvice
public class GlobalControllerAdvice {

	@Autowired
	private AutenticacionRepository repoAuth;

	@ModelAttribute("usuarioActual")
	public Usuario cargarUsuarioActual() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
			return null;
		}
		return repoAuth.findByUsernameIgnoreCase(auth.getName()).map(Autenticacion::getUsuario).orElse(null);
	}
}