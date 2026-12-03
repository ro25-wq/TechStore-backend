package cl.techstore.exceptions;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.*; import java.util.Map;
@RestControllerAdvice public class Errores {
@ExceptionHandler(ResponseStatusException.class) ResponseEntity<?> estado(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",e.getReason()==null?"Error":e.getReason()));}
@ExceptionHandler({org.springframework.web.bind.MethodArgumentNotValidException.class,org.springframework.http.converter.HttpMessageNotReadableException.class,IllegalArgumentException.class,ArithmeticException.class}) ResponseEntity<?> invalido(Exception e){return ResponseEntity.badRequest().body(Map.of("message","Datos inválidos. Revisa campos obligatorios, cantidades y precios."));}
@ExceptionHandler({org.springframework.dao.DataIntegrityViolationException.class,org.springframework.dao.OptimisticLockingFailureException.class}) ResponseEntity<?> conflicto(Exception e){return ResponseEntity.status(409).body(Map.of("message","Registro duplicado, relacionado o modificado. Actualiza e intenta nuevamente."));}
}
