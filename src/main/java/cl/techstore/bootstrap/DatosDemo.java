package cl.techstore.bootstrap;
import cl.techstore.entities.Producto;
import cl.techstore.entities.Usuario;
import cl.techstore.repositories.ProductoRepository;
import cl.techstore.services.ProductoService;
import cl.techstore.services.UsuarioService;

import org.springframework.context.annotation.*; import org.springframework.boot.CommandLineRunner; import org.springframework.beans.factory.annotation.Value; import com.fasterxml.jackson.databind.ObjectMapper;
@Configuration public class DatosDemo {
@Bean CommandLineRunner seed(ProductoRepository productos,ProductoService servicio,UsuarioService users,ObjectMapper mapper,@Value("${app.seed}") boolean enabled,@Value("${app.demo.password}") String password){return args->{if(!enabled)return;if(password.length()<8)throw new IllegalArgumentException("DEMO_PASSWORD requiere mínimo 8 caracteres");
if(productos.count()==0){try(var in=getClass().getResourceAsStream("/productos-demo.json")){for(var p:mapper.readValue(in,Producto[].class)){p.id=null;servicio.guardar(null,p);}}}
String[][] demo={{"111111111","Admin","admin@duoc.cl","administrador"},{"222222222","Vendedor","vendedor@duoc.cl","vendedor"},{"123456785","Cliente","cliente@gmail.com","cliente"}};
for(var d:demo)if(users.repositorio().findByCorreo(d[2]).isEmpty()){var u=new Usuario();u.run=d[0];u.nombre=d[1];u.apellido="TechStore";u.correo=d[2];u.tipoUsuario=d[3];u.password=password;users.crear(u,true);}
};}
}
