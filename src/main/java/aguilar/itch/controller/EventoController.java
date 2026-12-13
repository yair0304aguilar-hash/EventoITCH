package aguilar.itch.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Eventos;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.ICategoriaService;
import aguilar.itch.service.IEspacioService;
import aguilar.itch.service.IEventosService;

@Controller
@RequestMapping("/evento")
public class EventoController {

	@Autowired
	private IEventosService eventoService;

	@Autowired
	private ICategoriaService categoriaService;

	@Autowired
	private IEspacioService espacioService;

	@Autowired
	private agendaRepository repoAgenda;

	@GetMapping("/listarevento")
	public String mostrarTablaEventos(Model model) {
		List<Eventos> listaE = eventoService.buscarTodos();
		model.addAttribute("listaEventos", listaE);
		return "evento/listaEvento";
	}

	@GetMapping("/creareventos")
	public String mostrarRegistro(Model model) {
		Eventos evento = new Eventos();

		evento.setEstado("PROGRAMADO");
		evento.setEsAlAireLibre(false);

		model.addAttribute("evento", evento);

		model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
		model.addAttribute("espacios", espacioService.buscarTodos());

		return "evento/nuevoEvento";
	}

	@PostMapping("/guardar")
	public String guardarEvento(Eventos evento, RedirectAttributes attributes) {
		eventoService.guardar(evento);
		attributes.addFlashAttribute("msg", "Registro del evento guardado correctamente.");
		return "redirect:/evento/listarevento";
	}

	@GetMapping("/editar/{id}")
	public String editarEvento(@PathVariable("id") Integer idEvento, Model model) {
		Eventos evento = eventoService.buscarPorId(idEvento);
		model.addAttribute("evento", evento);

		model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
		model.addAttribute("espacios", espacioService.buscarTodos());

		return "evento/nuevoEvento";
	}

	@GetMapping("/detalle/{id}")
	public String detalle(@PathVariable("id") Integer id, Model model) {
		Eventos evento = eventoService.buscarPorId(id);
		Agenda agenda = repoAgenda.findFirstByEventoIdOrderByFechaInicioAscHoraInicioAsc(id);
		model.addAttribute("evento", evento);
		model.addAttribute("agenda", agenda);
		return "evento/detalleEvento";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer idEvento, RedirectAttributes attributes) {
		try {
			eventoService.eliminar(idEvento);
			attributes.addFlashAttribute("msg", "El evento fue eliminado correctamente.");
		} catch (DataIntegrityViolationException e) {
			attributes.addFlashAttribute("msgError",
					"Error: No se puede eliminar el evento porque ya está asignado a una Agenda.");
		}
		return "redirect:/evento/listarevento";
	}

	@GetMapping("/buscar")
	public String buscarEvento(@RequestParam(name = "query", required = false) String query, Model model) {
		List<Eventos> eventosEncontrados;

		if (query != null && !query.trim().isEmpty()) {
			eventosEncontrados = eventoService.buscarPorMultiplesCriterios(query);
		} else {
			eventosEncontrados = eventoService.buscarTodos();
		}

		model.addAttribute("listaEventos", eventosEncontrados);
		return "evento/listaEvento";
	}
}