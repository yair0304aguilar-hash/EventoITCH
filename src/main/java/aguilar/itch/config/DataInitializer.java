package aguilar.itch.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import aguilar.itch.model.TipoUsuario;
import aguilar.itch.model.Usuario;
import aguilar.itch.service.IAutenticacionService;
import aguilar.itch.service.ITipoUsuarioService;
import aguilar.itch.service.IUsuarioService;

@Component
public class DataInitializer implements CommandLineRunner {

	@Autowired
	private ITipoUsuarioService tipoUsuarioService;

	@Autowired
	private IUsuarioService usuarioService;

	@Autowired
	private IAutenticacionService autenticacionService;

	@Override
	public void run(String... args) throws Exception {
		crearTipoSiNoExiste("ADMINISTRADOR", "Control total de la plataforma EventoITCH");
		crearTipoSiNoExiste("ORGANIZADOR", "Gestión de eventos, espacios, agenda, clima y reportes");
		crearTipoSiNoExiste("DOCENTE", "Participación y organización de actividades académicas");
		crearTipoSiNoExiste("ESTUDIANTE", "Inscripción a eventos, pase QR y descarga de constancias");
		crearTipoSiNoExiste("INVITADO", "Participante externo en eventos institucionales");

		// Crear usuario admin por defecto
		if (autenticacionService.buscarPorUsername("admin") == null) {
			TipoUsuario rolAdmin = tipoUsuarioService.buscarPorNombre("ADMINISTRADOR");
			Usuario admin = new Usuario();
			admin.setNombre("Administrador");
			admin.setApellidos("Sistema ITCH");
			admin.setNumeroControl("ADMIN001");
			admin.setEmail("admin@itch.edu.mx");
			admin.setTipoUsuario(rolAdmin);
			admin.setEstado(1);

			usuarioService.guardar(admin);
			autenticacionService.guardarCredenciales(admin, "admin", "admin123");
		}
	}

	private void crearTipoSiNoExiste(String nombre, String descripcion) {
		if (tipoUsuarioService.buscarPorNombre(nombre) == null) {
			TipoUsuario tipo = new TipoUsuario();
			tipo.setNombre(nombre);
			tipo.setDescripcion(descripcion);
			tipo.setEstatus(1);
			tipoUsuarioService.guardar(tipo);
		}
	}
}