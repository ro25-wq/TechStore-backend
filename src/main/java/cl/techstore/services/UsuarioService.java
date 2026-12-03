package cl.techstore.services;
import cl.techstore.entities.Usuario;
import cl.techstore.repositories.UsuarioRepository;

import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus; import java.util.*;
@Service @Transactional public class UsuarioService {
final UsuarioRepository users; final BCryptPasswordEncoder passwords;
public UsuarioService(UsuarioRepository u,BCryptPasswordEncoder p){users=u;passwords=p;}
public UsuarioRepository repositorio(){return users;}
public BCryptPasswordEncoder codificador(){return passwords;}
public Usuario crear(Usuario u,boolean admin){
if(u.password==null||u.password.length()<8||u.password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Contraseña: mínimo 8 caracteres");
u.correo=u.correo.trim().toLowerCase(Locale.ROOT);u.run=u.run.trim().toUpperCase(Locale.ROOT);
if(users.existsById(u.run)||users.findByCorreo(u.correo).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Correo o RUN registrado");
if(!admin)u.tipoUsuario="cliente";
if(!List.of("administrador","vendedor","cliente").contains(u.tipoUsuario))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Rol inválido");
u.password=passwords.encode(u.password);return users.save(u);
}
public void validarRegistro(Usuario u){
if(u.run==null||!u.run.matches("[0-9]{6,8}[0-9Kk]"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"RUN inválido");
String run=u.run.toUpperCase(Locale.ROOT);int suma=0,m=2;
for(int i=run.length()-2;i>=0;i--){suma+=(run.charAt(i)-'0')*m;m=m==7?2:m+1;}
int dv=11-suma%11;String esperado=dv==11?"0":dv==10?"K":String.valueOf(dv);
if(!run.endsWith(esperado))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"RUN inválido");
try{var fecha=java.time.LocalDate.parse(u.fechaNacimiento);if(java.time.Period.between(fecha,java.time.LocalDate.now(java.time.ZoneId.of("America/Santiago"))).getYears()<18)throw new IllegalArgumentException();}
catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Debes ser mayor de 18 años e indicar una fecha válida");}
if(u.direccion==null||u.direccion.isBlank()||u.region==null||u.region.isBlank()||u.comuna==null||u.comuna.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Completa dirección, región y comuna");
}
public Usuario obtener(String run){return users.findById(run).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Usuario no encontrado"));}
}
