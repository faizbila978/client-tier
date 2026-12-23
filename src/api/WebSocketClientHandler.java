package api;

import java.net.URI;
import java.util.function.Consumer;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

public class WebSocketClientHandler extends WebSocketClient {
    private final Consumer<String> messageHandler;
    private final Consumer<Boolean> statusHandler;
    private volatile boolean shuttingDown = false;

    public WebSocketClientHandler(
            URI serverUri,
            Consumer<String> messageHandler,
            Consumer<Boolean> statusHandler) {
        super(serverUri);
        this.messageHandler = messageHandler;
        this.statusHandler = statusHandler;
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("WebSocket connected to " + getURI());
        if (statusHandler != null) {
            statusHandler.accept(true);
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
        if (statusHandler != null) {
            statusHandler.accept(false);
        }
        if (!shuttingDown) {
            Thread reconnectThread = new Thread(() -> {
                try {
                    Thread.sleep(4000);
                    if (!shuttingDown) {
                        reconnect();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception ignored) {
                }
            }, "ws-reconnect-thread");
            reconnectThread.setDaemon(true);
            reconnectThread.start();
        }
    }

    @Override
    public void onError(Exception ex) {
        System.err.println("WebSocket error: " + ex.getMessage());
    }

    public void shutdown() {
        shuttingDown = true;
        close();
    }
}
