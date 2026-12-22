package com.smartxerox.pricing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartxerox.pricing.dto.PricingProfileRequest;
import com.smartxerox.pricing.dto.QuoteRequest;
import com.smartxerox.pricing.enums.PaperSize;
import com.smartxerox.pricing.enums.PrintSides;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PricingControllerIntegrationTest {
    private static final String KEY = "test-pricing-key";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void quoteUsesDefaultProfileAndReturnsBreakdown() throws Exception {
        UUID shopId = UUID.randomUUID();
        QuoteRequest request = new QuoteRequest(shopId, 4, 2, null, PaperSize.A4, PrintSides.DUPLEX, false);
        String body = mvc.perform(post("/api/v1/pricing/quote").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.impressions").value(8))
                .andExpect(jsonPath("$.sheets").value(4))
                .andExpect(jsonPath("$.printingCharge").value(4.00))
                .andExpect(jsonPath("$.paperCharge").value(2.00))
                .andExpect(jsonPath("$.total").value(6.00))
                .andReturn().getResponse().getContentAsString();
        assertNotNull(mapper.readTree(body).get("shopId"));
    }

    @Test
    void profileUpdateRequiresAdminKeyAndPersistsRates() throws Exception {
        UUID shopId = UUID.randomUUID();
        PricingProfileRequest request = new PricingProfileRequest("INR", new BigDecimal("1.25"),
                new BigDecimal("5.00"), new BigDecimal("0.75"), new BigDecimal("2.00"), new BigDecimal("18.00"));
        String payload = mapper.writeValueAsString(request);

        mvc.perform(put("/api/v1/pricing/profiles/" + shopId).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/pricing/profiles/" + shopId).header("X-Pricing-Admin-Key", "wrong")
                .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isUnauthorized());

        mvc.perform(put("/api/v1/pricing/profiles/" + shopId).header("X-Pricing-Admin-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bwInkPerPage").value(1.25))
                .andExpect(jsonPath("$.taxPercent").value(18.00));

        QuoteRequest quote = new QuoteRequest(shopId, 2, 1, null, PaperSize.A4, PrintSides.SIMPLEX, false);
        mvc.perform(post("/api/v1/pricing/quote").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(quote)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.printingCharge").value(2.50))
                .andExpect(jsonPath("$.paperCharge").value(1.50))
                .andExpect(jsonPath("$.subtotal").value(4.00))
                .andExpect(jsonPath("$.taxAmount").value(0.72))
                .andExpect(jsonPath("$.total").value(4.72));
    }

    @Test
    void invalidProfileAndQuoteRequestsReturnBadRequest() throws Exception {
        UUID shopId = UUID.randomUUID();
        String invalidProfile = "{\"currency\":\"INR\",\"bwInkPerPage\":-1,\"colorInkPerPage\":2,\"paperPerA4Sheet\":0.5,\"a3Multiplier\":2,\"taxPercent\":101}";
        mvc.perform(put("/api/v1/pricing/profiles/" + shopId).header("X-Pricing-Admin-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON).content(invalidProfile))
                .andExpect(status().isBadRequest());

        QuoteRequest invalidQuote = new QuoteRequest(shopId, 0, 1, null, PaperSize.A4, PrintSides.SIMPLEX, false);
        mvc.perform(post("/api/v1/pricing/quote").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(invalidQuote)))
                .andExpect(status().isBadRequest());
    }
}
