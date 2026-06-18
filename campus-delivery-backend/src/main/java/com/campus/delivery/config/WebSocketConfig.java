package com.campus.delivery.config;

import com.campus.delivery.websocket.DeliveryWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 配置 (实时推送配送位置、订单状态)
 * <p>
 * 端点: ws://host:8080/ws/delivery
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final DeliveryWebSocketHandler handler;

    public WebSocketConfig(DeliveryWebSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/delivery")
                // 允许所有来源 (生产环境按需收紧)
                .setAllowedOrigins("*");
    }
}
