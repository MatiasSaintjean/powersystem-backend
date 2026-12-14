package cl.powersystem.web;
import cl.powersystem.service.AuthService; import jakarta.validation.Valid; import jakarta.validation.constraints.NotBlank; import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/auth") public class AuthController {
 private final AuthService auth; public AuthController(AuthService auth){this.auth=auth;}
 public record Login(@NotBlank String usuario,@NotBlank String clave){}
 public record Refresh(@NotBlank String refreshToken){}
 public record Logout(@NotBlank String refreshToken){}
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Login d){return auth.login(d.usuario(),d.clave());}
 @PostMapping("/refresh") public Map<String,Object> refresh(@Valid @RequestBody Refresh d){return auth.refresh(d.refreshToken());}
 @PostMapping("/logout") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void logout(@Valid @RequestBody Logout d){auth.logout(d.refreshToken());}
}
