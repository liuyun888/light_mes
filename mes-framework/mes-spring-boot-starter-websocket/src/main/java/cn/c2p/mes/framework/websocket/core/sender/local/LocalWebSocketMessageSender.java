package cn.c2p.mes.framework.websocket.core.sender.local;

import cn.c2p.mes.framework.websocket.core.sender.AbstractWebSocketMessageSender;
import cn.c2p.mes.framework.websocket.core.sender.WebSocketMessageSender;
import cn.c2p.mes.framework.websocket.core.session.WebSocketSessionManager;

/**
 * 本地的 {@link WebSocketMessageSender} 实现类
 *
 * 注意：仅仅适合单机场景！！！
 *
 * @author lyk
 */
public class LocalWebSocketMessageSender extends AbstractWebSocketMessageSender {

    public LocalWebSocketMessageSender(WebSocketSessionManager sessionManager) {
        super(sessionManager);
    }

}
