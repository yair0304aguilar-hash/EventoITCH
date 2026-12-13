package aguilar.itch.service;

import java.util.List;
import aguilar.itch.model.Notificacion;

public interface INotificacionService {

	List<Notificacion> buscarTodas();

	Notificacion buscarPorId(Integer id);

	String guardarNotificacion(Notificacion notificacion);

	void enviarAlertaAutomatica(String usuario, String titulo, String mensaje, String tipo);

	int notificarInscritosEvento(Integer eventoId, String titulo, String mensaje, String tipo);

	String marcarComoLeida(Integer id);

	void eliminar(Integer id);

	List<Notificacion> buscarPorTexto(String query);

	List<Notificacion> buscarPorTipo(String tipo);

	long contarNoLeidas();
}