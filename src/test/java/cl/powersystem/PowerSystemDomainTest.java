package cl.powersystem;

import cl.powersystem.domain.Product;
import cl.powersystem.security.JwtService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PowerSystemDomainTest {
    @Test void productUpdatesKeepCatalogFieldsAndStock() {
        Product p=new Product("equipo-1","EQ-001","Notebook","Computación",20000,0,50,"Equipo","/productos/equipo.jpg");
        p.update("EQ-001","Notebook","Computación",20000,0,50,"Equipo","/productos/equipo.jpg",true,15);
        p.adjustStock(-2);
        assertEquals(48,p.getStock());
        assertEquals(15,p.getDiscount());
        p.adjustStock(2);
        assertEquals(50,p.getStock());
    }

    @Test void jwtContainsIdentityAndRoleAndCanBeVerified() {
        JwtService jwt=new JwtService("local-test-secret-key-that-is-longer-than-32-bytes",60000);
        var claims=jwt.parse(jwt.create(9L,"jperez","user"));
        assertEquals("jperez",claims.getSubject());
        assertEquals("user",claims.get("role",String.class));
        assertEquals(9,((Number)claims.get("uid")).longValue());
        assertEquals("access",claims.get("type",String.class));
        var refresh=jwt.parseRefresh(jwt.createRefresh(9L,"jperez","user"));
        assertEquals("refresh",refresh.get("type",String.class));
        assertThrows(IllegalArgumentException.class,()->jwt.parseRefresh(jwt.create(9L,"jperez","user")));
    }
}
