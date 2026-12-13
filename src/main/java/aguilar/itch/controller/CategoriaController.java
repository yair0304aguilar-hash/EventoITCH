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

import aguilar.itch.model.Categoria;
import aguilar.itch.service.ICategoriaService;

@Controller
@RequestMapping("/categoria")
public class CategoriaController {

	// INYECCION DE DEPENDENCIAS
	@Autowired
	private ICategoriaService categoriaService;

	@GetMapping("/listaCategoria")
	public String mostrarTablaCategoria(Model model) {
		List<Categoria> listaC = categoriaService.buscarTodasCategoria();
		model.addAttribute("listaCategorias", listaC);

		return "categoria/listaCategoria"; 
	}

	@GetMapping("/nuevaCategoria")
	public String mostrarRegistro(Model model) {
		Categoria categoria = new Categoria();
		categoria.setEstado(1); 
		model.addAttribute("categoria", categoria);
		return "categoria/nuevaCategoria";
	}

	@PostMapping("/guardar")
	public String guardarCategoria(Categoria cate, RedirectAttributes attributes) {
		categoriaService.guardarCategoria(cate);
		
		attributes.addFlashAttribute("msg", "Registro de categoría guardado correctamente");
		System.out.println("Categoria guardada: " + cate);

		return "redirect:/categoria/listaCategoria";
	}

	@GetMapping("/editar/{id}")
	public String editarC(@PathVariable("id") Integer idCategoria, Model model) {
		Categoria categoria = categoriaService.buscarCategoriaPorId(idCategoria);
		model.addAttribute("categoria", categoria);
		return "categoria/nuevaCategoria";
	}

	@GetMapping("/detalle/{idCategoria}")
	public String verDetalleCategoria(@PathVariable("idCategoria") Integer idCat, Model model) {
		Categoria categoria = categoriaService.buscarCategoriaPorId(idCat);
		model.addAttribute("categoria", categoria);
		return "categoria/detalleCategoria";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer idCategoria, RedirectAttributes attributes) {
		try {
			Categoria cat = categoriaService.buscarCategoriaPorId(idCategoria);
			
			if (cat != null) {
				cat.setEstado(0);
				categoriaService.guardarCategoria(cat);
				attributes.addFlashAttribute("msg", "La categoría fue eliminada correctamente.");
			}

		} catch (Exception e) {
			attributes.addFlashAttribute("msgError", "Error: No se pudo procesar la solicitud de eliminación.");
		}

		return "redirect:/categoria/listaCategoria";
	}

	@GetMapping("/buscar")
	public String buscarCategoria(@RequestParam(name = "query", required = false) String query, Model model) {

		List<Categoria> categoriasEncontradas = new java.util.LinkedList<>();

		if (query != null && !query.trim().isEmpty()) {
			try {
				int id = Integer.parseInt(query);
				Categoria cat = categoriaService.buscarCategoriaPorId(id);
				if (cat != null) {
					categoriasEncontradas.add(cat);
				}
			} catch (NumberFormatException e) {
				if (query.length() == 1) {
					categoriasEncontradas = categoriaService.buscarPorLetra(query);
				} else {
					categoriasEncontradas = categoriaService.buscarPorNombre(query);
				}
			}
		} else {
			categoriasEncontradas = categoriaService.buscarTodasCategoria();
		}

		model.addAttribute("listaCategorias", categoriasEncontradas);

		return "categoria/listaCategoria"; 
	}
}