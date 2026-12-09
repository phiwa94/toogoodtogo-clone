package com.fhtechnikum.toogodtogo_clone;

import com.fhtechnikum.toogodtogo_clone.dto.ReservationDto;
import com.fhtechnikum.toogodtogo_clone.dto.TokenResponseDto;
import com.fhtechnikum.toogodtogo_clone.entity.*;
import com.fhtechnikum.toogodtogo_clone.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ResourcePermissionsTests {

    private static final String STORE = """
            {"name":"Bakery","street":"Markt 1","postalCode":"1200","city":"Wien"}
            """;
    private static final String USER = """
            {"firstName":"New","lastName":"Name","email":"new@example.org","password":"password123"}
            """;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired PasswordEncoder encoder;
    @Autowired UserRepository users;
    @Autowired StoreRepository stores;
    @Autowired OfferRepository offers;
    @Autowired ReservationRepository reservations;

    private UserEntity user(String name, String role) {
        return users.save(new UserEntity(name, "Test", name + "@example.org",
                encoder.encode("password123"), role));
    }

    // not in course material: log in through the api so requests use the real jwt filter
    private String bearer(UserEntity user) throws Exception {
        String response = mvc.perform(post("/auth/token").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"password123"}
                                """.formatted(user.getEmail())))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + mapper.readValue(response, TokenResponseDto.class).token();
    }

    private OfferEntity offer() {
        StoreEntity store = stores.save(new StoreEntity("Bakery", "", "Markt 1", "1200", "Wien"));
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        return offers.save(new OfferEntity("Bread", "", 2, 4, 3, start, start.plusHours(1), store));
    }

    @Test
    void listingUsersRequiresLogin() throws Exception {
        mvc.perform(get("/users")).andExpect(status().isUnauthorized());
    }

    @Test
    void onlyAdminsCanCreateStores() throws Exception {
        String token = bearer(user("alex", "ROLE_USER"));
        mvc.perform(post("/stores").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(STORE))
                .andExpect(status().isForbidden());

        String admin = bearer(user("admin", "ROLE_ADMIN"));
        mvc.perform(post("/stores").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(STORE))
                .andExpect(status().isCreated());
    }

    @Test
    void userCanUpdateOwnAccountAndAdminCanUpdateAnotherAccount() throws Exception {
        UserEntity alex = user("alex", "ROLE_USER");
        UserEntity robin = user("robin", "ROLE_USER");
        String token = bearer(alex);
        mvc.perform(get("/users/{id}", alex.getId()).header("Authorization", token))
                .andExpect(status().isOk());
        mvc.perform(get("/users/{id}/reservations", robin.getId()).header("Authorization", token))
                .andExpect(status().isForbidden());
        mvc.perform(put("/users/{id}", robin.getId()).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(USER))
                .andExpect(status().isForbidden());
        mvc.perform(put("/users/{id}", alex.getId()).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(USER))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(alex.getId().toString()));

        String admin = bearer(user("admin", "ROLE_ADMIN"));
        mvc.perform(get("/users/{id}", robin.getId()).header("Authorization", admin))
                .andExpect(status().isOk());
        mvc.perform(put("/users/{id}", robin.getId()).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(USER.replace("new@", "robin@")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(robin.getId().toString()));
    }

    @Test
    void anotherUsersReservationIsForbidden() throws Exception {
        UserEntity owner = user("robin", "ROLE_USER");
        ReservationEntity reservation = reservations.save(new ReservationEntity(owner, offer(), 1));
        String path = "/reservations/" + reservation.getId();
        String other = bearer(user("alex", "ROLE_USER"));

        mvc.perform(get(path).header("Authorization", other)).andExpect(status().isForbidden());
        mvc.perform(put(path).header("Authorization", other).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CANCELLED\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete(path).header("Authorization", other)).andExpect(status().isForbidden());
        mvc.perform(get(path).header("Authorization", bearer(owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RESERVED"));
        mvc.perform(delete(path).header("Authorization", bearer(user("admin", "ROLE_ADMIN"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void newReservationBelongsToTokenUser() throws Exception {
        UserEntity owner = user("alex", "ROLE_USER");
        OfferEntity offer = offer();
        String response = mvc.perform(post("/reservations").header("Authorization", bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"offerId":"%s","quantity":1}
                                """.formatted(offer.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(owner.getId().toString()))
                .andReturn().getResponse().getContentAsString();
        ReservationDto created = mapper.readValue(response, ReservationDto.class);
        assertEquals(owner.getId(), reservations.findById(created.id()).orElseThrow().getUser().getId());
    }
}
