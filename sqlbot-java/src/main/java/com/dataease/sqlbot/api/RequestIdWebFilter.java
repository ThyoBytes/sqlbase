package com.dataease.sqlbot.api;

import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.regex.Pattern;

/** 为每个请求生成或透传脱敏的请求 ID，并同时写入响应头和下游请求上下文。 */
@Component
public class RequestIdWebFilter implements WebFilter {
    private static final String HEADER = "X-Request-ID";
    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9._:-]{1,64}");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String supplied = exchange.getRequest().getHeaders().getFirst(HEADER);
        String requestId = supplied != null && SAFE_ID.matcher(supplied).matches()
                ? supplied : UUID.randomUUID().toString();
        exchange.getResponse().getHeaders().set(HEADER, requestId);
        ServerWebExchange enriched = exchange.mutate()
                .request(builder -> builder.headers(headers -> headers.set(HEADER, requestId)))
                .build();
        return chain.filter(enriched).contextWrite(context -> context.put(HEADER, requestId));
    }
}
