package cl.techstore;
import org.springframework.context.annotation.*; import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*; import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.*;
import javax.crypto.spec.SecretKeySpec; import java.nio.charset.StandardCharsets; import java.util.*; import org.springframework.web.cors.*;
@Configuration public class SecurityConfig {
@Bean BCryptPasswordEncoder passwords(){return new BCryptPasswordEncoder();}
@Bean SecretKeySpec key(@Value("${app.jwt.secret}") String secret){ if(secret.getBytes(StandardCharsets.UTF_8).length<32) throw new IllegalArgumentException("JWT_SECRET requiere al menos 32 bytes"); return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"); }
@Bean JwtEncoder encoder(SecretKeySpec key){return new NimbusJwtEncoder(new com.nimbusds.jose.jwk.source.ImmutableSecret<>(key));}
@Bean JwtDecoder decoder(SecretKeySpec key){var d=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build(); d.setJwtValidator(JwtValidators.createDefaultWithIssuer("techstore")); return d;}
@Bean SecurityFilterChain security(HttpSecurity http,@Value("${app.cors.origin}") String origin)throws Exception {
var roles=new JwtGrantedAuthoritiesConverter();roles.setAuthoritiesClaimName("rol"); roles.setAuthorityPrefix("ROLE_");
var converter=new JwtAuthenticationConverter();converter.setJwtGrantedAuthoritiesConverter(roles);
http.csrf(c->c.disable()).cors(c->c.configurationSource(req->{var cfg=new CorsConfiguration();cfg.setAllowedOrigins(List.of(origin));cfg.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));cfg.setAllowedHeaders(List.of("Authorization","Content-Type"));return cfg;})).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
.authorizeHttpRequests(a->a.requestMatchers("/api/v1/auth/login","/api/v1/auth/registro","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll()
.requestMatchers(org.springframework.http.HttpMethod.GET,"/api/v1/productos/**").permitAll()
.requestMatchers("/api/v1/productos/**","/api/v1/usuarios/**").hasRole("administrador")
.requestMatchers(org.springframework.http.HttpMethod.GET,"/api/v1/ordenes").hasAnyRole("administrador","vendedor")
.requestMatchers(org.springframework.http.HttpMethod.POST,"/api/v1/ordenes").hasAnyRole("administrador","cliente")
.requestMatchers("/api/v1/ordenes/**","/api/v1/auth/me").authenticated().anyRequest().denyAll())
.oauth2ResourceServer(o->o.jwt(t->t.jwtAuthenticationConverter(converter)));return http.build();
}
}
