package aguilar.itch.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Notificacion;

public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {

	List<Notificacion> findAllByOrderByFechaEnvioDesc();

	List<Notificacion> findByUsuarioIgnoreCaseOrderByFechaEnvioDesc(String usuario);

	List<Notificacion> findByTipo(String tipo);

	List<Notificacion> findByLeido(Boolean leido);

	List<Notificacion> findByUsuarioContainingIgnoreCaseOrTituloContainingIgnoreCase(String usuario, String titulo);

	long countByLeidoFalse();
}