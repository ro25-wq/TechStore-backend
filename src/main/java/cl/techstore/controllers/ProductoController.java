package cl.techstore.controllers;
import cl.techstore.entities.Producto;
import cl.techstore.services.ProductoService;

import org.springframework.web.bind.annotation.*; import org.springframework.http.HttpStatus; import jakarta.validation.Valid; import java.util.List;
@RestController @RequestMapping("/api/v1/productos") public class ProductoController {
final ProductoService s; public ProductoController(ProductoService s){this.s=s;}
@GetMapping public List<Producto> lista(){return s.repositorio().findAll();}
@GetMapping("/{id}") public Producto uno(@PathVariable Long id){return s.obtener(id);}
@PostMapping @ResponseStatus(HttpStatus.CREATED) public Producto crear(@Valid @RequestBody Producto p){return s.guardar(null,p);}
@PutMapping("/{id}") public Producto editar(@PathVariable Long id,@Valid @RequestBody Producto p){return s.guardar(id,p);}
@DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void borrar(@PathVariable Long id){s.repositorio().delete(s.obtener(id));}
}
