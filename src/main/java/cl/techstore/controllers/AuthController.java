package cl.techstore.controllers;
import cl.techstore.entities.Usuario;
import cl.techstore.services.UsuarioService;

import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import org.springframework.web.server.ResponseStatusException; import org.springframework.security.oauth2.jwt.*; import org.springframework.security.oauth2.jose.jws.MacAlgorithm; import jakarta.validation.Valid; import java.time.Instant; import java.util.*;
@RestController @RequestMapping("/api/v1/auth") public class AuthController {
final UsuarioService service; final JwtEncoder encoder;
public AuthController(UsuarioService s,JwtEncoder e){service=s;encoder=e;}
public record Login(String correo,String password){}
@PostMapping("/login") public Map<String,Object> login(@RequestBody Login body){
var u=service.repositorio().findByCorreo(body.correo()==null?"":body.correo().trim().toLowerCase(Locale.ROOT)).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciales incorrectas"));
if(body.password()==null||!service.codificador().matches(body.password(),u.password))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciales incorrectas");
var now=Instant.now(); var claims=JwtClaimsSet.builder().issuer("techstore").subject(u.run).issuedAt(now).expiresAt(now.plusSeconds(3600)).claim("rol",u.tipoUsuario).build();
return Map.of("token",encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue(),"usuario",u);
}
@PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED) public Usuario registro(@Valid @RequestBody Usuario u){service.validarRegistro(u);return service.crear(u,false);}
@GetMapping("/me") public Usuario me(@org.springframework.security.core.annotation.AuthenticationPrincipal Jwt jwt){return service.obtener(jwt.getSubject());}
}
