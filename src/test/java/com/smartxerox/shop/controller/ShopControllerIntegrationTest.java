package com.smartxerox.shop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartxerox.shop.dto.RegisterShopRequest;
import com.smartxerox.shop.dto.UpdateShopStatusRequest;
import com.smartxerox.shop.enums.ShopStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ShopControllerIntegrationTest {
    private static final String ADMIN_KEY = "test-admin-key";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void shopRegistrationRequiresAdminKey() throws Exception {
        mvc.perform(post("/api/v1/shops").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void incorrectAdminKeyIsRejected() throws Exception {
        mvc.perform(post("/api/v1/shops").header("X-Shop-Admin-Key", "incorrect-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authorizedShopRegistrationReturnsCreatedAndClosedStatus() throws Exception {
        mvc.perform(post("/api/v1/shops").header("X-Shop-Admin-Key", ADMIN_KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shopCode").isNotEmpty())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.ownerName").value("Test Owner"))
                .andExpect(jsonPath("$.phone").value("+919876543210"));
    }

    @Test
    void invalidRegistrationReturnsBadRequest() throws Exception {
        String invalid = "{\"name\":\"\",\"ownerName\":\"\",\"phone\":\"abc\",\"address\":\"x\"}";
        mvc.perform(post("/api/v1/shops").header("X-Shop-Admin-Key", ADMIN_KEY)
                .contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    void publicShopAvailabilityCanBeRetrieved() throws Exception {
        String response = createShop();
        String id = objectMapper.readTree(response).get("id").asText();
        mvc.perform(get("/api/v1/shops/" + id + "/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acceptingOrders").value(false))
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void statusChangeRequiresAdminKeyAndAuthorizedChangeWorks() throws Exception {
        String response = createShop();
        String id = objectMapper.readTree(response).get("id").asText();
        String payload = objectMapper.writeValueAsString(new UpdateShopStatusRequest(ShopStatus.OPEN));

        mvc.perform(patch("/api/v1/shops/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                .content(payload)).andExpect(status().isUnauthorized());

        mvc.perform(patch("/api/v1/shops/" + id + "/status").header("X-Shop-Admin-Key", ADMIN_KEY)
                .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"));

        mvc.perform(get("/api/v1/shops/" + id + "/availability"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.acceptingOrders").value(true));
    }

    @Test
    void publicShopCodeLookupIsCaseInsensitive() throws Exception {
        String response = createShop();
        String code = objectMapper.readTree(response).get("shopCode").asText();
        mvc.perform(get("/api/v1/shops/code/" + code.toLowerCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopCode").value(code))
                .andExpect(jsonPath("$.ownerName").doesNotExist())
                .andExpect(jsonPath("$.phone").doesNotExist());
    }

    @Test
    void publicShopLookupDoesNotExposeOwnerContactDetails() throws Exception {
        String response = createShop();
        String id = objectMapper.readTree(response).get("id").asText();
        mvc.perform(get("/api/v1/shops/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Integration Xerox"))
                .andExpect(jsonPath("$.ownerName").doesNotExist())
                .andExpect(jsonPath("$.phone").doesNotExist());
    }

    @Test
    void qrEndpointReturnsPng() throws Exception {
        String response = createShop();
        String id = objectMapper.readTree(response).get("id").asText();
        byte[] png = mvc.perform(get("/api/v1/shops/" + id + "/qr"))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn().getResponse().getContentAsByteArray();
        assertTrue(png.length > 100);
        assertEquals((byte) 0x89, png[0]);
        assertEquals((byte) 0x50, png[1]);
        assertEquals((byte) 0x4E, png[2]);
        assertEquals((byte) 0x47, png[3]);
    }

    @Test
    void unknownShopReturnsNotFound() throws Exception {
        mvc.perform(get("/api/v1/shops/00000000-0000-0000-0000-000000000001"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }


    @Test
    void malformedJsonReturnsBadRequestInsteadOfInternalServerError() throws Exception {
        mvc.perform(post("/api/v1/shops").header("X-Shop-Admin-Key", ADMIN_KEY)
                .contentType(MediaType.APPLICATION_JSON).content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void invalidShopIdReturnsBadRequest() throws Exception {
        mvc.perform(get("/api/v1/shops/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void unsupportedHttpMethodReturnsMethodNotAllowed() throws Exception {
        mvc.perform(put("/api/v1/shops"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }


    @Test
    void unlistedApiRouteIsDeniedByDefault() throws Exception {
        mvc.perform(get("/api/v1/shops/internal/diagnostics"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unlistedMutationRouteIsDeniedByDefault() throws Exception {
        mvc.perform(post("/api/v1/shops/internal/rebuild"))
                .andExpect(status().isForbidden());
    }

    private String createShop() throws Exception {
        return mvc.perform(post("/api/v1/shops").header("X-Shop-Admin-Key", ADMIN_KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    private RegisterShopRequest validRequest() {
        return new RegisterShopRequest("Integration Xerox", "Test Owner",
                "+919876543210", "Hyderabad, Telangana");
    }
}
