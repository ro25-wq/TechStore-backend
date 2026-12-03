package cl.techstore.controllers;
import cl.techstore.entities.Usuario;
import cl.techstore.services.UsuarioService;

import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import jakarta.validation.Valid; import java.util.*;
@RestController @RequestMapping("/api/v1/usuarios") public class UsuarioController {
final UsuarioService s; public UsuarioController(UsuarioService s){this.s=s;}
@GetMapping public List<Usuario> lista(){return s.repositorio().findAll();}
@GetMapping("/{run}") public Usuario uno(@PathVariable String run){return s.obtener(run);}
@PostMapping @ResponseStatus(HttpStatus.CREATED) public Usuario crear(@Valid @RequestBody Usuario u){s.validarRegistro(u);return s.crear(u,true);}
@PutMapping("/{run}") public Usuario editar(@PathVariable String run,@Valid @RequestBody Usuario u){var old=s.obtener(run);old.nombre=u.nombre;old.apellido=u.apellido;old.correo=u.correo.trim().toLowerCase(Locale.ROOT);old.direccion=u.direccion;old.region=u.region;old.comuna=u.comuna;return s.repositorio().save(old);}
@DeleteMapping("/{run}") @ResponseStatus(HttpStatus.NO_CONTENT) public void borrar(@PathVariable String run,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt){if(run.equals(jwt.getSubject()))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"No puedes eliminar tu propia cuenta");s.repositorio().delete(s.obtener(run));}
}
