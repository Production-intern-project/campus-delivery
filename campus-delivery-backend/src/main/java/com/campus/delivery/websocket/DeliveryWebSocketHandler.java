package com.campus.delivery.websocket;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 配送 WebSocket 处理器
 * <p>
 * 用于实时推送：
 *  1. 配送资源位置 (1 秒一次)
 *  2. 订单状态变更
 *  3. 模拟过程进度
 * <p>
 * 使用线程安全的 ConcurrentHashMap 管理所有连接。
 */
@Slf4j
@Component
public class DeliveryWebSocketHandler extends TextWebSocketHandler {

    /** 所有在线会话 (sessionId -> session) */
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /** 按 topic 分组订阅 (topic -> sessionId 集合) */
    private final Map<String, Set<String>> topicSubscribers = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), session);
        log.info("WebSocket 连接建立: {}，当前在线: {}", session.getId(), sessions.size());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();
        // 客户端可发送订阅消息 {"action":"subscribe","topic":"delivery_123"}
        try {
            Map<String, Object> msg = JSONUtil.parseObj(payload);
            String action = (String) msg.get("action");
            String topic = (String) msg.get("topic");
            if ("subscribe".equals(action) && topic != null) {
                topicSubscribers.computeIfAbsent(topic, k -> ConcurrentHashMap.newKeySet())
                        .add(session.getId());
                log.info("会话 {} 订阅 topic: {}", session.getId(), topic);
            } else if ("unsubscribe".equals(action) && topic != null) {
                Set<String> subs = topicSubscribers.get(topic);
                if (subs != null) {
                    subs.remove(session.getId());
                }
            }
        } catch (Exception e) {
            log.warn("无法解析 WebSocket 消息: {}", payload);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        // 清理所有订阅
        topicSubscribers.values().forEach(set -> set.remove(session.getId()));
        log.info("WebSocket 连接关闭: {}，剩余在线: {}", session.getId(), sessions.size());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket 传输异常: {}", session.getId(), exception);
        sessions.remove(session.getId());
    }

    /* ===================== 业务推送方法 ===================== */

    /**
     * 广播给所有连接 (用于全局推送，如模拟进度)
     */
    public void broadcast(Object data) {
        String json = JSONUtil.toJsonStr(data);
        sessions.values().forEach(session -> send(session, json));
    }

    /**
     * 按 topic 推送 (如某个订单的实时位置)
     */
    public void sendToTopic(String topic, Object data) {
        Set<String> subs = topicSubscribers.get(topic);
        if (subs == null || subs.isEmpty()) {
            return;
        }
        String json = JSONUtil.toJsonStr(data);
        subs.forEach(sid -> {
            WebSocketSession session = sessions.get(sid);
            if (session != null) {
                send(session, json);
            }
        });
    }

    /**
     * 推送配送资源位置 (高频，1 秒一次)
     */
    public void pushResourceLocation(Object locationData) {
        broadcast(Map.of(
                "type", "RESOURCE_LOCATION",
                "data", locationData,
                "timestamp", System.currentTimeMillis()
        ));
    }

    /**
     * 推送订单状态变更
     */
    public void pushOrderStatus(Long orderId, String status) {
        broadcast(Map.of(
                "type", "ORDER_STATUS",
                "data", Map.of("orderId", orderId, "status", status),
                "timestamp", System.currentTimeMillis()
        ));
    }

    private void send(WebSocketSession session, String json) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException e) {
            log.error("推送失败: {}", session.getId(), e);
        }
    }

    public int onlineCount() {
        return sessions.size();
    }
}
