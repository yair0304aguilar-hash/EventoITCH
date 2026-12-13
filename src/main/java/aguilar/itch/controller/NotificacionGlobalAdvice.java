package aguilar.itch.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Notificacion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;
import aguilar.itch.service.INotificacionService;

@ControllerAdvice
public class NotificacionGlobalAdvice {

	@Autowired
	private INotificacionService notificacionService;

	@Autowired
	private AutenticacionRepository repoAuth;

	private List<Notificacion> obtenerNotificacionesDelUsuarioActual() {
		List<Notificacion> todas = notificacionService.buscarTodas();
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
			return List.of();
		}

		boolean esGestor = auth.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ADMINISTRADOR") || a.getAuthority().equals("ORGANIZADOR"));
		if (esGestor) {
			return todas;
		}

		Usuario yo = repoAuth.findByUsernameIgnoreCase(auth.getName()).map(Autenticacion::getUsuario).orElse(null);
		if (yo == null) {
			return List.of();
		}

		return todas.stream()
				.filter(n -> n.getUsuario() != null && (n.getUsuario().equalsIgnoreCase(yo.getNombreCompleto())
						|| n.getUsuario().equalsIgnoreCase(yo.getNumeroControl())
						|| n.getUsuario().equalsIgnoreCase(yo.getEmail())))
				.collect(Collectors.toList());
	}

	@ModelAttribute("notificacionesGlobal")
	public List<Notificacion> cargarNotificaciones() {
		List<Notificacion> propias = obtenerNotificacionesDelUsuarioActual();
		return propias.size() > 8 ? propias.subList(0, 8) : propias;
	}

	@ModelAttribute("noLeidasGlobal")
	public long contarNoLeidas() {
		return obtenerNotificacionesDelUsuarioActual().stream().filter(n -> !Boolean.TRUE.equals(n.getLeido())).count();
	}
}