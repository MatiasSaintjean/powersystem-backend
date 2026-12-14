package cl.powersystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.MediaType;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
    @Autowired MockMvc http;

    @Test void publicCatalogIsSeededAndSwaggerIsPublished() throws Exception {
        http.perform(get("/api/products")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(14));
        http.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test void loginIssuesJwtAndRoleProtectedRoutesEnforceAuthorization() throws Exception {
        var result=http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"usuario\":\"admin\",\"clave\":\"Admin123\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.refreshToken").isNotEmpty()).andReturn();
        String token=com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(result.getResponse().getContentAsString()).get("token").asText();
        http.perform(get("/api/admin/products").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(14));
        http.perform(get("/api/cart")).andExpect(status().isUnauthorized());
        var customer=http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"usuario\":\"jperez\",\"clave\":\"User123\"}"))
            .andExpect(status().isOk()).andReturn();
        String customerToken=com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(customer.getResponse().getContentAsString()).get("token").asText();
        http.perform(get("/api/admin/products").header("Authorization","Bearer "+customerToken)).andExpect(status().isForbidden());
        String refresh=com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(customer.getResponse().getContentAsString()).get("refreshToken").asText();
        var rotated=http.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content("{\"refreshToken\":\""+refresh+"\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty()).andReturn();
        http.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content("{\"refreshToken\":\""+refresh+"\"}"))
            .andExpect(status().isUnauthorized());
        String activeRefresh=com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(rotated.getResponse().getContentAsString()).get("refreshToken").asText();
        http.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON).content("{\"refreshToken\":\""+activeRefresh+"\"}"))
            .andExpect(status().isNoContent());
        http.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content("{\"refreshToken\":\""+activeRefresh+"\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test void rentalCheckoutAndReturnUpdateStockAndHistory() throws Exception {
        var login=http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"usuario\":\"jperez\",\"clave\":\"User123\"}"))
            .andExpect(status().isOk()).andReturn();
        String token=com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(login.getResponse().getContentAsString()).get("token").asText();
        String auth="Bearer "+token;
        http.perform(post("/api/cart/items/equipo-1").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":1}"))
            .andExpect(status().isOk());
        http.perform(put("/api/cart/days").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content("{\"dias\":3}"))
            .andExpect(status().isOk());
        http.perform(get("/api/cart/quote").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(60000));
        String delivery="{\"nombre\":\"Juan Pérez\",\"email\":\"cliente@example.test\",\"direccion\":\"Calle de prueba 123\",\"comuna\":\"Santiago\",\"metodo\":\"retiro\",\"resultado\":\"aprobado\",\"aceptado\":true}";
        var rentalResponse=http.perform(post("/api/rentals").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(delivery))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("Confirmado")).andReturn();
        String rentalId=com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(rentalResponse.getResponse().getContentAsString()).get("id").asText();
        http.perform(get("/api/products/equipo-1")).andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(49));
        var admin=http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"usuario\":\"admin\",\"clave\":\"Admin123\"}"))
            .andExpect(status().isOk()).andReturn();
        String adminToken=com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(admin.getResponse().getContentAsString()).get("token").asText();
        http.perform(post("/api/admin/rentals/"+rentalId+"/return").header("Authorization","Bearer "+adminToken))
            .andExpect(status().isNoContent());
        http.perform(get("/api/products/equipo-1")).andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(50));
    }

    @Test void rejectedPaymentKeepsCartAndStock() throws Exception {
        var login=http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"usuario\":\"mrojas\",\"clave\":\"User123\"}"))
            .andExpect(status().isOk()).andReturn();
        String token=com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(login.getResponse().getContentAsString()).get("token").asText();
        String auth="Bearer "+token;
        http.perform(post("/api/cart/items/equipo-1").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":1}"))
            .andExpect(status().isOk());
        String delivery="{\"nombre\":\"María Rojas\",\"email\":\"cliente@example.test\",\"direccion\":\"Calle de prueba 123\",\"comuna\":\"Santiago\",\"metodo\":\"retiro\",\"resultado\":\"rechazado\",\"aceptado\":true}";
        http.perform(post("/api/rentals").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(delivery))
            .andExpect(status().is(402));
        http.perform(get("/api/cart").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1));
        http.perform(get("/api/products/equipo-1")).andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(50));
    }
}
