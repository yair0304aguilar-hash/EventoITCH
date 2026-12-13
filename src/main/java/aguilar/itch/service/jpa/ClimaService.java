package aguilar.itch.service.jpa;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Clima;
import aguilar.itch.model.Espacio;
import aguilar.itch.model.Eventos;
import aguilar.itch.repositorio.ClimaRepository;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.repositorio.eventoRepository;
import aguilar.itch.service.IClimaService;
import aguilar.itch.service.IEspacioService;
import aguilar.itch.service.INotificacionService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class ClimaService implements IClimaService {

	private static final double UMBRAL_LLUVIA_PORCENTAJE = 50.0;
	private static final double UMBRAL_VIENTO_KMH = 35.0;

	@Autowired
	private ClimaRepository repoClima;

	@Autowired
	private eventoRepository repoEventos;

	@Autowired
	private agendaRepository repoAgenda;

	@Autowired
	private IEspacioService espacioService;

	@Autowired
	private INotificacionService notificacionService;

	@Override
	public List<Clima> buscarTodos() {
		return repoClima.findAllByOrderByFechaConsultaDesc();
	}

	@Override
	public Clima buscarPorId(Integer id) {
		return repoClima.findById(id).orElse(null);
	}

	@Override
	@Transactional
	public Clima consultarPronosticoEvento(Integer eventoId, String ciudad, Double latitud, Double longitud) {
		Eventos evento = repoEventos.findById(eventoId).orElse(null);
		if (evento == null) {
			return null;
		}

		double lat = (latitud != null) ? latitud : 17.5506;
		double lon = (longitud != null) ? longitud : -99.5058;
		String nombreCiudad = (ciudad != null && !ciudad.trim().isEmpty()) ? ciudad.trim() : "Chilpancingo, Guerrero";

		// Obtener la fecha programada del evento en Agenda 
		Agenda agendaEvento = repoAgenda.findFirstByEventoIdOrderByFechaInicioAscHoraInicioAsc(eventoId);
		LocalDate fechaObjetivo = (agendaEvento != null && agendaEvento.getFechaInicio() != null)
				? agendaEvento.getFechaInicio()
				: LocalDate.now();

		double temperatura = 26.0;
		double probLluvia = 10.0;
		double viento = 12.0;
		String condicion = "Despejado";

		try {
			String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
					+ "&daily=temperature_2m_max,precipitation_probability_max,wind_speed_10m_max,weather_code"
					+ "&current=temperature_2m,wind_speed_10m,weather_code"
					+ "&timezone=America%2FMexico_City&forecast_days=16";

			java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder()
					.connectTimeout(java.time.Duration.ofSeconds(8)).build();

			java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder().uri(java.net.URI.create(url))
					.header("User-Agent", "EventoITCH/1.0").GET().build();

			java.net.http.HttpResponse<String> response = client.send(request,
					java.net.http.HttpResponse.BodyHandlers.ofString());

			ObjectMapper mapper = new ObjectMapper();
			JsonNode root = mapper.readTree(response.body());
			JsonNode daily = root.path("daily");
			JsonNode fechas = daily.path("time");

			int indiceDia = -1;
			for (int i = 0; i < fechas.size(); i++) {
				if (fechas.get(i).asText().equals(fechaObjetivo.toString())) {
					indiceDia = i;
					break;
				}
			}

			if (indiceDia >= 0) {
				temperatura = daily.path("temperature_2m_max").get(indiceDia).asDouble();
				probLluvia = daily.path("precipitation_probability_max").get(indiceDia).asDouble();
				viento = daily.path("wind_speed_10m_max").get(indiceDia).asDouble();
				int weatherCode = daily.path("weather_code").get(indiceDia).asInt();
				condicion = traducirCodigoClima(weatherCode);
			} else {
				JsonNode current = root.path("current");
				temperatura = current.path("temperature_2m").asDouble();
				viento = current.path("wind_speed_10m").asDouble();
				probLluvia = 15.0;
				condicion = traducirCodigoClima(current.path("weather_code").asInt());
			}
		} catch (Exception e) {
			e.printStackTrace();
			condicion = "Sin conexión a Open-Meteo (" + e.getClass().getSimpleName() + ")";
		}

		// Evaluar riesgo únicamente si el evento o su espacio es al aire libre
		boolean alAireLibre = Boolean.TRUE.equals(evento.getEsAlAireLibre())
				|| (evento.getEspacio() != null && Boolean.TRUE.equals(evento.getEspacio().getEsAlAireLibre()));

		boolean enRiesgo = alAireLibre && (probLluvia >= UMBRAL_LLUVIA_PORCENTAJE || viento >= UMBRAL_VIENTO_KMH);

		Clima clima = new Clima();
		clima.setEvento(evento);
		clima.setCiudad(nombreCiudad);
		clima.setLatitud(lat);
		clima.setLongitud(lon);
		clima.setTemperatura(temperatura);
		clima.setProbabilidadLluvia(probLluvia);
		clima.setVelocidadViento(viento);
		clima.setCondicionClimatica(condicion);
		clima.setFechaConsulta(LocalDateTime.now());
		clima.setAlertaRiesgo(enRiesgo);

		repoClima.save(clima);

		if (enRiesgo && !"CANCELADO".equals(evento.getEstado()) && !"FINALIZADO".equals(evento.getEstado())) {
			evento.setEstado("EN_RIESGO");
			repoEventos.save(evento);
		}

		return clima;
	}

	@Override
	@Transactional
	public String tomarDecisionRiesgo(Integer climaId, String decision, Integer nuevoEspacioId) {
		Clima clima = buscarPorId(climaId);
		if (clima == null || clima.getEvento() == null) {
			return "ERROR: No se encontró el registro climático o el evento asociado.";
		}

		Eventos evento = clima.getEvento();

		switch (decision) {
		case "MANTENER":
			evento.setEstado("MANTENIDO");
			clima.setAlertaRiesgo(false);
			repoEventos.save(evento);
			repoClima.save(clima);
			return "OK: Se decidió mantener el evento '" + evento.getTitulo() + "' según lo planeado.";

		case "CAMBIO_UBICACION":
			if (nuevoEspacioId == null) {
				return "ERROR: Debes seleccionar un nuevo espacio para cambiar la ubicación.";
			}
			Espacio nuevoEspacio = espacioService.buscarPorId(nuevoEspacioId);
			if (nuevoEspacio == null) {
				return "ERROR: El espacio seleccionado no existe.";
			}
			evento.setEspacio(nuevoEspacio);
			evento.setEsAlAireLibre(nuevoEspacio.getEsAlAireLibre());
			evento.setEstado("CAMBIO_UBICACION");
			clima.setAlertaRiesgo(false);
			repoEventos.save(evento);
			repoClima.save(clima);

			// Actualizar también el espacio en su agenda vigente
			Agenda agenda = repoAgenda.findFirstByEventoIdOrderByFechaInicioAscHoraInicioAsc(evento.getId());
			if (agenda != null) {
				agenda.setEspacio(nuevoEspacio);
				repoAgenda.save(agenda);
			}

			notificacionService.notificarInscritosEvento(evento.getId(), "Cambio de ubicación: " + evento.getTitulo(),
					"Por condiciones meteorológicas, el evento se trasladó al espacio: " + nuevoEspacio.getNombre()
							+ ".",
					"EMAIL");
			return "OK: Ubicación actualizada a '" + nuevoEspacio.getNombre() + "' y participantes notificados.";

		case "REPROGRAMAR":
			evento.setEstado("REPROGRAMADO");
			clima.setAlertaRiesgo(false);
			repoEventos.save(evento);
			repoClima.save(clima);
			return "REDIRECT_AGENDA";

		case "CANCELAR":
			evento.setEstado("CANCELADO");
			clima.setAlertaRiesgo(false);
			repoEventos.save(evento);
			repoClima.save(clima);

			// Cancelar también su agenda
			Agenda agendaCancel = repoAgenda.findFirstByEventoIdOrderByFechaInicioAscHoraInicioAsc(evento.getId());
			if (agendaCancel != null) {
				agendaCancel.setEstadoDisponibilidad("CANCELADO");
				repoAgenda.save(agendaCancel);
			}

			notificacionService.notificarInscritosEvento(evento.getId(),
					"Evento cancelado por clima: " + evento.getTitulo(), "Lamentamos informarte que el evento '"
							+ evento.getTitulo() + "' fue cancelado debido a condiciones meteorológicas adversas.",
					"EMAIL");
			return "OK: Evento cancelado y notificación enviada a todos los usuarios inscritos.";

		default:
			return "ERROR: Decisión no reconocida.";
		}
	}

	private String traducirCodigoClima(int code) {
		if (code == 0)
			return "Cielo despejado";
		if (code >= 1 && code <= 3)
			return "Parcialmente nublado";
		if (code == 45 || code == 48)
			return "Neblina";
		if (code >= 51 && code <= 57)
			return "Llovizna ligera";
		if (code >= 61 && code <= 67)
			return "Lluvia moderada a fuerte";
		if (code >= 80 && code <= 82)
			return "Chubascos / Lluvia intensa";
		if (code >= 95)
			return "Tormenta eléctrica";
		return "Nublado variable";
	}

	@Override
	public void eliminar(Integer id) {
		repoClima.deleteById(id);
	}
}