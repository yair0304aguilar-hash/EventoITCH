package aguilar.itch.security;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import aguilar.itch.service.IAutenticacionService;

@Configuration
@EnableWebSecurity
public class DatabaseWebSecurity {

	@Autowired
	private IAutenticacionService autenticacionService;

	@Bean
	UserDetailsManager usuarios(DataSource dataSource) {
		JdbcUserDetailsManager users = new JdbcUserDetailsManager(dataSource);

		users.setUsersByUsernameQuery("SELECT a.username, a.passwordHash, u.estado " + "FROM autenticacion a "
				+ "INNER JOIN usuarios u ON a.usuario_id = u.id " + "WHERE a.username = ?");

		users.setAuthoritiesByUsernameQuery("SELECT a.username, t.nombre " + "FROM autenticacion a "
				+ "INNER JOIN tipo_usuario t ON a.tipo_usuario_id = t.id " + "WHERE a.username = ?");

		return users;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationSuccessHandler loginSuccessHandler() {
		return (request, response, authentication) -> {
			autenticacionService.actualizarUltimoAcceso(authentication.getName());
			response.sendRedirect("/");
		};
	}

	@Bean
	public SecurityFilterChain filtrosUsuarios(HttpSecurity http) throws Exception {

		CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
		requestHandler.setCsrfRequestAttributeName(null);

		http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
				.csrfTokenRequestHandler(requestHandler).ignoringRequestMatchers("/notificaciones/marcarTodasLeidas"))
				.headers(
						headers -> headers.frameOptions(frame -> frame.sameOrigin()))
				.authorizeHttpRequests(authorize -> authorize

						// 1. Recursos estáticos y rutas públicas
						.requestMatchers("/css/**", "/js/**", "/images/**", "/Imagenes/**", "/assets/**",
								"/bootstrap/**", "/img-espacios/**", "/usuarios-img/**")
						.permitAll()
						.requestMatchers("/", "/inicio", "/login", "/registrarse", "/guardarRegistro",
								"/evento/detalle/**", "/clima/**")
						.permitAll()

						// 2.  ADMINISTRADOR
						.requestMatchers("/usuarios/**", "/tipoUsuario/**").hasAuthority("ADMINISTRADOR")

						// 3. Reportes
						.requestMatchers("/reportes/**", "/reporte/**").hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR")

						// 4. Consulta y CRUD de Eventos
						.requestMatchers("/evento/listarevento", "/evento/buscar")
						.hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR", "DOCENTE", "ESTUDIANTE", "INVITADO")
						.requestMatchers("/evento/**", "/categoria/**", "/espacio/**", "/agenda/**")
						.hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR")

						// 5. Inscripciones
						.requestMatchers("/inscripciones/listaInscripciones", "/inscripciones/nuevaInscripcion",
								"/inscripciones/guardar", "/inscripciones/detalle/**", "/inscripciones/buscar",
								"/inscripciones/cancelar/**", "/inscripciones/solicitar")
						.hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR", "ESTUDIANTE", "INVITADO", "DOCENTE")
						.requestMatchers("/inscripciones/**").hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR")

						// 6. Asistencia
						.requestMatchers("/asistencia/listaAsistencia", "/asistencia/buscar", "/asistencia/detalle/**")
						.hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR", "DOCENTE", "ESTUDIANTE", "INVITADO")
						.requestMatchers("/asistencia/editar/**", "/asistencia/eliminar").hasAuthority("ADMINISTRADOR")
						.requestMatchers("/asistencia/**").hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR")

						// 7. Códigos QR, Constancias y Notificaciones
						.requestMatchers("/qr/validar").hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR")
						.requestMatchers("/qr/**", "/constancias/**", "/constancia/**", "/notificaciones/**")
						.hasAnyAuthority("ADMINISTRADOR", "ORGANIZADOR", "DOCENTE", "ESTUDIANTE", "INVITADO")

						.anyRequest().authenticated())

				.formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
						.successHandler(loginSuccessHandler()).failureUrl("/login?error=true").permitAll())

				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout=true").permitAll());

		return http.build();
	}
}