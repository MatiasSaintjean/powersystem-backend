package cl.powersystem.web;
import cl.powersystem.repository.UserRepository; import cl.powersystem.service.CommerceService; import io.swagger.v3.oas.annotations.security.SecurityRequirement; import org.springframework.http.HttpStatus; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api") @SecurityRequirement(name="bearerAuth") public class CommerceController {
 private final CommerceService commerce;private final UserRepository users;public CommerceController(CommerceService c,UserRepository u){commerce=c;users=u;}
 private Long uid(Authentication a){return users.findByUsernameIgnoreCase(a.getName()).orElseThrow().getId();}
 @GetMapping("/cart") public Map<String,Object> cart(Authentication a){return commerce.readCart(uid(a));}
 @PutMapping("/cart/days") public Map<String,Object> days(Authentication a,@RequestBody Map<String,Integer> d){return commerce.setDays(uid(a),d.getOrDefault("dias",1));}
 @PostMapping("/cart/items/{id}") public Map<String,Object> add(Authentication a,@PathVariable String id,@RequestBody(required=false) Map<String,Integer> b){return commerce.add(uid(a),id,b==null?1:b.getOrDefault("cantidad",1));}
 @PutMapping("/cart/items/{id}") public Map<String,Object> update(Authentication a,@PathVariable String id,@RequestBody Map<String,Integer> b){return commerce.updateItem(uid(a),id,b.getOrDefault("cantidad",1));}
 @DeleteMapping("/cart/items/{id}") public Map<String,Object> remove(Authentication a,@PathVariable String id){return commerce.remove(uid(a),id);}
 @GetMapping("/cart/quote") public Map<String,Object> quote(Authentication a){return commerce.quote(uid(a));}
 @PostMapping("/rentals") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> checkout(Authentication a,@RequestBody Map<String,Object> delivery){return commerce.checkout(uid(a),delivery);}
 @GetMapping("/rentals") public List<Map<String,Object>> rentals(Authentication a){boolean admin=a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_admin"));return commerce.rentals(uid(a),admin);}
 @PostMapping("/admin/rentals/{id}/return") @ResponseStatus(HttpStatus.NO_CONTENT) public void returnRental(@PathVariable String id){commerce.returnRental(id);}
}
