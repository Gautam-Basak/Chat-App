package com.javaminds.chatapp.websocket;


import com.javaminds.chatapp.model.WebSocketMessage;
import com.javaminds.chatapp.model.payload.*;
import com.javaminds.chatapp.websocket.codec.MessageDecoder;
import com.javaminds.chatapp.websocket.codec.MessageEncoder;
import com.javaminds.chatapp.websocket.config.SpringConfigurator;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import java.security.Principal;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * WebSocket websocket for the chat.
 */
@ServerEndpoint(
        value = "/chat",
        decoders = MessageDecoder.class,
        encoders = MessageEncoder.class,
        configurator = SpringConfigurator.class
)
public class ChatEndpoint {

    private static final Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        String username = getUsername(session);
        welcomeUser(session, username);
        broadcastUserConnected(session, username);
        broadcastAvailableUsers();
    }

    @OnMessage
    public void onMessage(Session session, WebSocketMessage message) {
        if (message.getPayload() instanceof SendTextMessagePayload) {
            SendTextMessagePayload payload = (SendTextMessagePayload) message.getPayload();
            broadcastTextMessage(getUsername(session), payload.getContent());
        }
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        String username = getUsername(session);
        broadcastUserDisconnected(username);
        broadcastAvailableUsers();
    }

    private String getUsername(Session session) {
        Principal userPrincipal = session.getUserPrincipal();
        return userPrincipal != null ? userPrincipal.getName() : "Anonymous";
    }

    private void welcomeUser(Session session, String username) {
        WelcomeUserPayload payload = new WelcomeUserPayload();
        payload.setUsername(username);
        session.getAsyncRemote().sendObject(new WebSocketMessage(payload));
    }

    private void broadcastUserConnected(Session currentSession, String username) {
        BroadcastConnectedUserPayload payload = new BroadcastConnectedUserPayload();
        payload.setUsername(username);
        broadcast(currentSession, new WebSocketMessage(payload));
    }

    private void broadcastUserDisconnected(String username) {
        BroadcastDisconnectedUserPayload payload = new BroadcastDisconnectedUserPayload();
        payload.setUsername(username);
        broadcast(new WebSocketMessage(payload));
    }

    private void broadcastTextMessage(String username, String text) {
        BroadcastTextMessagePayload payload = new BroadcastTextMessagePayload();
        payload.setUsername(username);
        payload.setContent(text);
        broadcast(new WebSocketMessage(payload));
    }

    private void broadcastAvailableUsers() {
        Set<String> usernames = sessions.stream()
                .map(this::getUsername)
                .filter(name -> name != null && !name.isBlank())
                .collect(Collectors.toSet());

        BroadcastAvailableUsersPayload payload = new BroadcastAvailableUsersPayload();
        payload.setUsernames(usernames);
        broadcast(new WebSocketMessage(payload));
    }

    private void broadcast(WebSocketMessage message) {
        synchronized (sessions) {
            for (Session session : sessions) {
                if (session.isOpen()) {
                    session.getAsyncRemote().sendObject(message);
                }
            }
        }
    }

    private void broadcast(Session ignoredSession, WebSocketMessage message) {
        synchronized (sessions) {
            for (Session session : sessions) {
                if (session.isOpen() && !session.getId().equals(ignoredSession.getId())) {
                    session.getAsyncRemote().sendObject(message);
                }
            }
        }
    }
}