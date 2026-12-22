package com.smartxerox.shop.security;

import com.smartxerox.document.security.DocumentServiceKeyFilter;
import com.smartxerox.order.security.OrderAdminKeyFilter;
import com.smartxerox.payment.security.PaymentAdminKeyFilter;
import com.smartxerox.pricing.security.PricingAdminKeyFilter;
import com.smartxerox.printer.security.PrinterAdminKeyFilter;
import com.smartxerox.queue.security.PrintAgentKeyFilter;
import com.smartxerox.queue.security.QueueAdminKeyFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${smartxerox.admin-api-key:}") String shopKey,
            @Value("${smartxerox.security.service-key:}") String documentKey,
            @Value("${smartxerox.security.pricing-admin-key:}") String pricingKey,
            @Value("${smartxerox.security.printer-admin-key:}") String printerKey,
            @Value("${smartxerox.security.order-admin-key:}") String orderKey,
            @Value("${smartxerox.security.payment-admin-key:}") String paymentKey,
            @Value("${smartxerox.security.queue-admin-key:}") String queueKey,
            @Value("${smartxerox.security.print-agent-key:}") String agentKey) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/health",
                    "/api/v1/shops/*", "/api/v1/shops/code/*",
                    "/api/v1/shops/*/availability", "/api/v1/shops/*/qr").permitAll()
                .requestMatchers("/api/v1/documents/**", "/api/v1/pricing/**",
                    "/api/v1/orders/**", "/api/v1/payments/**",
                    "/api/v1/printers/**", "/api/v1/print-jobs/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/shops").permitAll()
                .requestMatchers(HttpMethod.PATCH, "/api/v1/shops/*/status").permitAll()
                .anyRequest().denyAll())
            .addFilterBefore(new AdminApiKeyFilter(shopKey), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new DocumentServiceKeyFilter(documentKey), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new PricingAdminKeyFilter(pricingKey), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new PrinterAdminKeyFilter(printerKey), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new OrderAdminKeyFilter(orderKey), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new PaymentAdminKeyFilter(paymentKey), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new QueueAdminKeyFilter(queueKey), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new PrintAgentKeyFilter(agentKey), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
