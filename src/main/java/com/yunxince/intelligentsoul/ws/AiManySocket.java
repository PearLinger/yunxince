package com.yunxince.intelligentsoul.ws;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.dto.AiTransferRulesQuestionDTO;
import com.yunxince.intelligentsoul.dto.AiTransferRulesQuestionResultDTO;
import com.yunxince.intelligentsoul.service.AiTransferRulesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/15 19:25
 */
@Slf4j
@ServerEndpoint(value = "/aimanysocket/{questionTemplateId}")
@Service
public class AiManySocket {


    /**
     * 静态变量，用来记录当前在线连接数。应该把它设计成线程安全的。
     */
    private static int onlineCount = 0;

    /**
     * concurrent包的线程安全Set，用来存放每个客户端对应的MyWebSocket对象。
     */
    public static ConcurrentHashMap<String,List<Session>> webSocketMap = new ConcurrentHashMap<>();

    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    /**
     * 传过来的用户
     */

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(@PathParam(value = "questionTemplateId") String questionTemplateId,Session session) {

        /**加入set中*/
        List<Session> sessions = webSocketMap.getOrDefault(questionTemplateId,new ArrayList<>());
        sessions.add(session);
        webSocketMap.put(questionTemplateId, sessions);
        /**在线数加1*/
        addOnlineCount();
        log.info("ai评测有新连接加入！当前在线人数为{},questionTemplateId:{}" , getOnlineCount(),questionTemplateId);
        sendToView(session, "-连接已建立-");
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(@PathParam(value = "questionTemplateId") String questionTemplateId,Session session) throws IOException {
        if (webSocketMap.get(questionTemplateId) != null) {
            List<Session> sessionsNew = new ArrayList<>();
            List<Session> sessions = webSocketMap.get(questionTemplateId);
            for (int i = 0; i < sessions.size(); i++) {
                if (!sessions.get(i).equals(session)) {
                    sessionsNew.add(sessions.get(i));
                }
            }
            /** 从set中删除 */
            webSocketMap.put(questionTemplateId,sessionsNew);
            /** 在线数减1 */
            subOnlineCount();
            log.info("ai评测有一连接关闭！当前在线人数为{},questionTemplateId:{}" , getOnlineCount(),questionTemplateId);
        }
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(@PathParam(value = "questionTemplateId") String questionTemplateId,String message, Session session) {
        log.info("来自客户端的消息{},questionTemplateId:{}" ,message,questionTemplateId);
        AiTransferRulesQuestionDTO aiTransferRulesQuestionDTO = JsonUtils.fromJson(message,
                AiTransferRulesQuestionDTO.class);
        aiTransferRulesQuestionDTO.setQuestionTemplateId(questionTemplateId);
        AiTransferRulesQuestionResultDTO aiTransferRulesQuestionResultDTO = SpringUtil.getBean(AiTransferRulesService.class).getAiTransferRulesQuestionResultDTO(aiTransferRulesQuestionDTO);
        sendToView(questionTemplateId,JsonUtils.toJson(aiTransferRulesQuestionResultDTO),session);
    }

    /**
     * 发生错误时调用
     **/
    @OnError
    public void onError(Session session,Throwable error) {
        log.error("ai评测发生错误",error);
    }


    /**
     * @param questionTemplateId
     * @param message
     */
    public void sendToView(String questionTemplateId, String message,Session sendSession) {

        try {
            if (webSocketMap.get(questionTemplateId) != null) {
                List<Session> sessions = webSocketMap.get(questionTemplateId);
                if (CollUtil.isNotEmpty(sessions)) {
                    for (Session session : sessions) {
                            session.getBasicRemote().sendText(message);
                    }
                }
            } else {
                log.info("当前用户不在线");
            }
        } catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }

    public void sendToView(Session session,String message) {
        try {
            session.getBasicRemote().sendText(message);
        }catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }

    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        AiManySocket.onlineCount++;
    }

    public static synchronized void subOnlineCount() {
        AiManySocket.onlineCount--;
    }

}
