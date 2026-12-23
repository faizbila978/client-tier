package api;

import java.net.URI;
import java.util.function.Consumer;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

public class WebSocketClientHandler extends WebSocketClient {
    private final Consumer<String> messageHandler;
    private final Consumer<Boolean> connectionStatusHandler;
    private volatile boolean manualClose = false;

    public WebSocketClientHandler(URI serverUri, Consumer<String> messageHandler) {
        this(serverUri, messageHandler, null);
    }

    public WebSocketClientHandler(URI serverUri, Consumer<String> messageHandler,
            Consumer<Boolean> connectionStatusHandler) {
        super(serverUri);
        this.messageHandler = messageHandler;
        this.connectionStatusHandler = connectionStatusHandler;
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("WebSocket connected");
        if (connectionStatusHandler != null) {
            connectionStatusHandler.accept(true);
        }
    }

    @Override
    public void onMessage(String message) {
        if (messageHandler != null) {
            messageHandler.accept(message);
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("WebSocket closed: " + reason);
        if (connectionStatusHandler != null) {
            connectionStatusHandler.accept(false);
        }
        if (manualClose) {
            return;
        }
        Thread reconnectThread = new Thread(() -> {
            try {
                Thread.sleep(5000);
                if (!manualClose) {
                    reconnect();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "ws-reconnect");
        reconnectThread.setDaemon(true);
        reconnectThread.start();
    }

    @Override
    public void onError(Exception ex) {
        System.err.println("WebSocket error: " + ex.getMessage());
        if (connectionStatusHandler != null) {
            connectionStatusHandler.accept(false);
        }
    }

    public void shutdown() {
        manualClose = true;
        close();
    }
}
