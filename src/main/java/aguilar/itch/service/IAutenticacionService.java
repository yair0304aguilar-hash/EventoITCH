package aguilar.itch.service;

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Usuario;

public interface IAutenticacionService {
	Autenticacion buscarPorUsername(String username);

	Autenticacion buscarPorUsuarioId(Integer usuarioId);

	String guardarCredenciales(Usuario usuario, String username, String passwordPlano);

	void actualizarUltimoAcceso(String username);
}