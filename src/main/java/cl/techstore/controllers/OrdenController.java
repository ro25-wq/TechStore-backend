package cl.techstore.controllers;
import cl.techstore.entities.Orden;
import cl.techstore.services.OrdenService;

import org.springframework.web.bind.annotation.*; import org.springframework.http.HttpStatus; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.oauth2.jwt.Jwt; import jakarta.validation.Valid; import java.util.List;
@RestController @RequestMapping("/api/v1/ordenes") public class OrdenController {
final OrdenService s;public OrdenController(OrdenService s){this.s=s;}
@GetMapping public List<Orden> lista(){return s.repositorio().findAll();}
@GetMapping("/mias") public List<Orden> mias(@AuthenticationPrincipal Jwt jwt){return s.repositorio().findByUsuarioRun(jwt.getSubject());}
@GetMapping("/{id}") public Orden uno(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){return s.obtener(id,jwt.getSubject(),jwt.getClaimAsString("rol"));}
@PostMapping @ResponseStatus(HttpStatus.CREATED) public Orden crear(@Valid @RequestBody OrdenService.Pedido p,@AuthenticationPrincipal Jwt jwt){return s.crear(p,jwt.getSubject());}
}
