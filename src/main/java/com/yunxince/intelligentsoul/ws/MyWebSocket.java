package com.yunxince.intelligentsoul.ws;

import cn.hutool.extra.spring.SpringUtil;
import com.yunxince.intelligentsoul.common.util.SerialCommonUtil;
import com.yunxince.intelligentsoul.service.IAssessmentGraphRecordService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Slf4j
@ServerEndpoint(value = "/websocket/{assessmentGraphRecordIdAndClientId}")
@Component
public class MyWebSocket {

    /**
     * 静态变量，用来记录当前在线连接数。应该把它设计成线程安全的。
     */
    private static int onlineCount = 0;

    /**
     * concurrent包的线程安全Set，用来存放每个客户端对应的MyWebSocket对象。
     */
    public static ConcurrentHashMap<String, Session> webSocketMap = new ConcurrentHashMap<>();

    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    private Session session;


    private static volatile MutablePair<Long, Long> ASSESSMENT_GRAPH_AND_TIME = MutablePair.of(null, null);


    public static MutablePair<Long, Long> getAssessmentGraphAndTime() {
        return ASSESSMENT_GRAPH_AND_TIME;
    }

    public static void initAssessmentGraphAndTime(MutablePair<Long, Long> assessmentGraphAndTime) {
        ASSESSMENT_GRAPH_AND_TIME = assessmentGraphAndTime;
    }

    public static void heartAssessmentGraphAndTime() {
        ASSESSMENT_GRAPH_AND_TIME.setValue(System.currentTimeMillis());
    }

    ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);


    public MyWebSocket() {
//        executor.scheduleAtFixedRate(this::checkTimeout, 0, 2000, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(@PathParam(value = "assessmentGraphRecordIdAndClientId") String assessmentGraphRecordIdAndClientId, Session session) {

        this.session = session;
        webSocketMap.put(assessmentGraphRecordIdAndClientId, session);
        addOnlineCount();
        System.out.println("有新连接加入！当前在线人数为" + getOnlineCount());
        sendToView(assessmentGraphRecordIdAndClientId, "-连接已建立-");
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(@PathParam(value = "assessmentGraphRecordIdAndClientId") String assessmentGraphRecordIdAndClientId) throws IOException {
        if (webSocketMap.get(assessmentGraphRecordIdAndClientId) != null) {
            webSocketMap.get(assessmentGraphRecordIdAndClientId).close();
            webSocketMap.remove(assessmentGraphRecordIdAndClientId);
            subOnlineCount();
            System.out.println("有一连接关闭！当前在线人数为" + getOnlineCount());
        }
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        if ("heart".equals(message)) {
            log.error("heart...");
            heartAssessmentGraphAndTime();
        }
    }

    public void checkTimeout() {
        if (ASSESSMENT_GRAPH_AND_TIME.getLeft() == null) {
            return;
        }
        boolean shouldClose = ASSESSMENT_GRAPH_AND_TIME.getRight() == null || System.currentTimeMillis() - ASSESSMENT_GRAPH_AND_TIME.getRight() > 5000;
        if (shouldClose && SpringUtil.getBean(IAssessmentGraphRecordService.class) != null) {
            log.error("超时关闭测评\n\n\n\n\n");
            SpringUtil.getBean(IAssessmentGraphRecordService.class).endRecord(ASSESSMENT_GRAPH_AND_TIME.getLeft());
            ASSESSMENT_GRAPH_AND_TIME = MutablePair.of(null, null);
        }
    }

    /**
     * 发生错误时调用
     **/
    @OnError
    public void onError(Session session, Throwable error) {
        System.out.println("发生错误");
        error.printStackTrace();
    }


    /**
     * @param assessmentGraphRecordIdAndClientId
     * @param message
     */
    public void sendToView(String assessmentGraphRecordIdAndClientId, String message) {

        try {
            if (webSocketMap.get(assessmentGraphRecordIdAndClientId) != null) {
                webSocketMap.get(assessmentGraphRecordIdAndClientId).getBasicRemote().sendText(message);
            } else {
                System.out.println("当前用户不在线");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendToView(Long assessmentGraphRecordId, String message) {
        if (assessmentGraphRecordId == null) {
            return;
        }
        for (Map.Entry<String, Session> entry : webSocketMap.entrySet()) {
            if (entry.getKey().startsWith(assessmentGraphRecordId.toString())) {
                try {
                    entry.getValue().getBasicRemote().sendText(message);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        MyWebSocket.onlineCount++;
    }

    public static synchronized void subOnlineCount() {
        MyWebSocket.onlineCount--;
    }

}

