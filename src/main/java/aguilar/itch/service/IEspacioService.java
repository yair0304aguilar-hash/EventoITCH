package aguilar.itch.service;

import java.util.List;
import aguilar.itch.model.Espacio;

public interface IEspacioService {
	List<Espacio> buscarTodos();

	Espacio buscarPorId(Integer idEspacio);

	void guardar(Espacio espacio);

	void eliminar(Integer idEspacio);

	List<Espacio> buscarPorNombre(String nombre);
}