package com.yunxince.intelligentsoul.ws;

import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONObject;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.dto.AiTransferRulesQuestionDTO;
import com.yunxince.intelligentsoul.dto.AiTransferRulesQuestionResultDTO;
import com.yunxince.intelligentsoul.service.AiTransferRulesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@ServerEndpoint(value = "/aisocket/{questionTemplateId}")
@Service
public class AiSocket {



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
    /**
     * 传过来的用户
     */

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(@PathParam(value = "questionTemplateId") String questionTemplateId, Session session) {

        this.session = session;
        /**加入set中*/
        webSocketMap.put(questionTemplateId, session);
        /**在线数加1*/
        addOnlineCount();
        log.info("ai评测有新连接加入！当前在线人数为{},questionTemplateId:{}" , getOnlineCount(),questionTemplateId);
        sendToView(questionTemplateId, "-连接已建立-");
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(@PathParam(value = "questionTemplateId") String questionTemplateId) throws IOException {
        if (webSocketMap.get(questionTemplateId) != null) {
            webSocketMap.get(questionTemplateId).close();
            /** 从set中删除 */
            webSocketMap.remove(questionTemplateId);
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
            sendToView(questionTemplateId,JsonUtils.toJson(aiTransferRulesQuestionResultDTO));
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
    public void sendToView(String questionTemplateId, String message) {

        try {
            if (webSocketMap.get(questionTemplateId) != null) {
                webSocketMap.get(questionTemplateId).getBasicRemote().sendText(message);
            } else {
                log.info("当前用户不在线");
            }
        } catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }

    public void sendToView(Long questionTemplateId, String message) {
        if (questionTemplateId == null) {
            return;
        }
        for (Map.Entry<String, Session> entry : webSocketMap.entrySet()) {
            if (entry.getKey().startsWith(questionTemplateId.toString())) {
                try {
                    entry.getValue().getBasicRemote().sendText(message);
                } catch (IOException e) {
                    log.error("发送消息失败", e);
                }
            }
        }
    }

    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        AiSocket.onlineCount++;
    }

    public static synchronized void subOnlineCount() {
        AiSocket.onlineCount--;
    }

}

