package com.alphabitagama.apigateway.filter;

import com.alphabitagama.apigateway.util.JwtUtil;
import com.alphabitagama.common.constant.HeaderConstants;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationGatewayFilterFactory extends AbstractGatewayFilterFactory<JwtAuthenticationGatewayFilterFactory.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    public JwtAuthenticationGatewayFilterFactory() {
        super(Config.class);
    }

    public static class Config {
        // configuration properties if any
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                return onError(exchange, "Missing authorization header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                try {
                    jwtUtil.validateToken(token);
                    Claims claims = jwtUtil.getClaims(token);

                    // Extract claims as defined in security model
                    String userId = String.valueOf(claims.get("id"));
                    String role = claims.get("role", String.class);
                    String educationLevel = claims.get("education_level", String.class);
                    String courseSection = claims.get("course_section", String.class);

                    ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
                            .header(HeaderConstants.USER_ID, userId)
                            .header(HeaderConstants.USER_ROLE, role != null ? role : "")
                            .header(HeaderConstants.EDUCATION_LEVEL, educationLevel != null ? educationLevel : "")
                            .header(HeaderConstants.COURSE_SECTION, courseSection != null ? courseSection : "")
                            .build();

                    return chain.filter(exchange.mutate().request(modifiedRequest).build());

                } catch (Exception e) {
                    return onError(exchange, "Invalid JWT token", HttpStatus.UNAUTHORIZED);
                }
            }

            return onError(exchange, "Invalid authorization header format", HttpStatus.UNAUTHORIZED);
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        // We could also write a standard ErrorResponse body here, but setting status code is standard for gateway filters
        return response.setComplete();
    }
}
