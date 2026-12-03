package cl.techstore;
import cl.techstore.entities.Categoria;
import cl.techstore.entities.Producto;
import cl.techstore.entities.Usuario;
import cl.techstore.repositories.CategoriaRepository;
import cl.techstore.repositories.OrdenRepository;
import cl.techstore.repositories.ProductoRepository;
import cl.techstore.services.UsuarioService;

import org.junit.jupiter.api.*; import org.springframework.beans.factory.annotation.Autowired; import org.springframework.boot.test.context.SpringBootTest; import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; import org.springframework.test.web.servlet.MockMvc; import com.fasterxml.jackson.databind.ObjectMapper; import java.math.BigDecimal; import java.util.*;
import java.time.Instant;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*; import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*; import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:techstore;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","app.jwt.secret=pruebas-techstore-clave-jwt-minimo-32-bytes","app.seed=false"})
@AutoConfigureMockMvc class IntegracionTest {
@Autowired MockMvc mvc; @Autowired ObjectMapper json; @Autowired UsuarioService users; @Autowired ProductoRepository products; @Autowired OrdenRepository orders; @Autowired CategoriaRepository categorias;
@Autowired JwtEncoder encoder;
@Autowired JwtDecoder decoder;
String cliente,vendedor,admin,otro; Producto p;
@BeforeEach void preparar() throws Exception {
orders.deleteAll(); products.deleteAll(); users.repositorio().deleteAll();
cliente=cuenta("1","cliente"); vendedor=cuenta("2","vendedor"); admin=cuenta("3","administrador");otro=cuenta("4","cliente");
categorias.save(new Categoria("accesorios"));
p=new Producto();p.codigo="P001";p.nombre="Mouse";p.precio=new BigDecimal("20000");p.categoria="accesorios";p.stock=5;p=products.saveAndFlush(p);
}
String cuenta(String run,String rol)throws Exception{var u=new Usuario();u.run=run;u.nombre="Usuario";u.apellido="Prueba";u.correo=run+"@gmail.com";u.password="Pruebas2026!";u.tipoUsuario=rol;users.crear(u,true);var res=mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(json.writeValueAsString(Map.of("correo",u.correo,"password","Pruebas2026!")))).andExpect(status().isOk()).andExpect(jsonPath("$.usuario.password").doesNotExist()).andReturn();return json.readTree(res.getResponse().getContentAsString()).get("token").asText();}
String pedido(int cantidad){return "{\"items\":[{\"id\":"+p.id+",\"cantidad\":"+cantidad+",\"precio\":1}],\"total\":1,\"cliente\":{\"nombre\":\"Cliente\"},\"direccion\":{\"calle\":\"Calle 1\",\"region\":\"Metropolitana\",\"comuna\":\"Santiago\"}}";}
@Test void permisos()throws Exception {
mvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
mvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
mvc.perform(get("/api/v1/usuarios").header("Authorization","Bearer "+vendedor)).andExpect(status().isForbidden());
mvc.perform(get("/api/v1/ordenes").header("Authorization","Bearer "+vendedor)).andExpect(status().isOk());
mvc.perform(get("/api/v1/ordenes").header("Authorization","Bearer "+cliente)).andExpect(status().isForbidden());
mvc.perform(delete("/api/v1/productos/"+p.id).header("Authorization","Bearer "+vendedor)).andExpect(status().isForbidden());
mvc.perform(get("/api/v1/usuarios").header("Authorization","Bearer "+admin)).andExpect(status().isOk());
}
@Test void totalServidorYPrivacidad()throws Exception{
var r=mvc.perform(post("/api/v1/ordenes").header("Authorization","Bearer "+cliente).contentType("application/json").content(pedido(2))).andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(40000)).andExpect(jsonPath("$.estado").value("Pendiente")).andReturn();
assertEquals(3,products.findById(p.id).orElseThrow().stock);
long id=json.readTree(r.getResponse().getContentAsString()).get("id").asLong();
mvc.perform(get("/api/v1/ordenes/"+id).header("Authorization","Bearer "+otro)).andExpect(status().isForbidden());
mvc.perform(get("/api/v1/ordenes/"+id).header("Authorization","Bearer "+vendedor)).andExpect(status().isOk());
}
@Test void stockYValidacion()throws Exception{
mvc.perform(post("/api/v1/ordenes").header("Authorization","Bearer "+cliente).contentType("application/json").content(pedido(6))).andExpect(status().isConflict());
assertEquals(5,products.findById(p.id).orElseThrow().stock);assertEquals(0,orders.count());
mvc.perform(post("/api/v1/ordenes").header("Authorization","Bearer "+cliente).contentType("application/json").content(pedido(0))).andExpect(status().isBadRequest());
}
@Test void registroNoEscalaRol()throws Exception{
var body=Map.of("run","123456785","fechaNacimiento","2000-01-01","direccion","Calle 1","region","Metropolitana","comuna","Santiago","nombre","Nuevo","apellido","Cliente","correo","nuevo@gmail.com","password","Cliente2026!","tipoUsuario","administrador");
mvc.perform(post("/api/v1/auth/registro").contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isCreated()).andExpect(jsonPath("$.tipoUsuario").value("cliente")).andExpect(jsonPath("$.password").doesNotExist());
assertTrue(users.repositorio().findById("123456785").orElseThrow().password.startsWith("$2"));
mvc.perform(post("/api/v1/auth/login").contentType("application/json").content("{\"correo\":\"1@gmail.com\",\"password\":\"incorrecta\"}")).andExpect(status().isUnauthorized());
}
@Test void crudProductoAdmin()throws Exception{
String body="{\"codigo\":\"P002\",\"nombre\":\"Teclado\",\"precio\":10000,\"stock\":3,\"stockCritico\":1,\"categoria\":\"computacion\"}";
var r=mvc.perform(post("/api/v1/productos").header("Authorization","Bearer "+admin).contentType("application/json").content(body)).andExpect(status().isCreated()).andReturn();
long id=json.readTree(r.getResponse().getContentAsString()).get("id").asLong();
mvc.perform(put("/api/v1/productos/"+id).header("Authorization","Bearer "+admin).contentType("application/json").content(body.replace("10000","15000"))).andExpect(status().isOk()).andExpect(jsonPath("$.precio").value(15000));
mvc.perform(delete("/api/v1/productos/"+id).header("Authorization","Bearer "+admin)).andExpect(status().isNoContent());
mvc.perform(get("/api/v1/productos/"+id)).andExpect(status().isNotFound());
}
@Test void jwtAlteradoRechazado()throws Exception{mvc.perform(get("/api/v1/usuarios").header("Authorization","Bearer "+admin+"x")).andExpect(status().isUnauthorized());}
@Test void jwtVencidoRequiereReautenticacionYConservaPermisos() throws Exception {
    var cuentas = Map.of("1", "cliente", "2", "vendedor", "3", "administrador");
    for (var cuenta : cuentas.entrySet()) {
        String run = cuenta.getKey();
        String rol = cuenta.getValue();
        Instant ahora = Instant.now();
        var claims = JwtClaimsSet.builder().issuer("techstore").subject(run).claim("rol", rol)
            .issuedAt(ahora.minusSeconds(7200)).expiresAt(ahora.minusSeconds(3600)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String vencido = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + vencido))
            .andExpect(status().isUnauthorized());

        var credenciales = Map.of("correo", run + "@gmail.com", "password", "Pruebas2026!");
        var respuesta = mvc.perform(post("/api/v1/auth/login").contentType("application/json")
            .content(json.writeValueAsString(credenciales)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.usuario.tipoUsuario").value(rol))
            .andReturn();
        String nuevo = json.readTree(respuesta.getResponse().getContentAsString()).get("token").asText();
        assertNotEquals(vencido, nuevo);
        var jwt = decoder.decode(nuevo);
        assertEquals(run, jwt.getSubject());
        assertEquals(rol, jwt.getClaimAsString("rol"));
        assertEquals(jwt.getIssuedAt().plusSeconds(3600), jwt.getExpiresAt());

        String bearer = "Bearer " + nuevo;
        mvc.perform(get("/api/v1/auth/me").header("Authorization", bearer)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/ordenes").header("Authorization", bearer))
            .andExpect(status().is(rol.equals("cliente") ? 403 : 200));
        mvc.perform(get("/api/v1/usuarios").header("Authorization", bearer))
            .andExpect(status().is(rol.equals("administrador") ? 200 : 403));
    }
}
@Test void swaggerDisponible()throws Exception{mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.info.title").value("TechStore API"));}
}
