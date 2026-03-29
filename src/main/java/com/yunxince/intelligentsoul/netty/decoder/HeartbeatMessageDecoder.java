package com.yunxince.intelligentsoul.netty.decoder;

import com.yunxince.intelligentsoul.netty.HeartbeatMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;

import java.util.List;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/20 0:24
 */
public class HeartbeatMessageDecoder extends MessageToMessageDecoder<ByteBuf> {
    @Override
    protected void decode(ChannelHandlerContext ctx,ByteBuf in,List out) throws Exception {
        // 假设心跳消息是一个简单的字符串 "HEARTBEAT"
        int readableBytes = in.readableBytes();
        byte[] bytes = new byte[readableBytes];
        in.readBytes(bytes);
        String message = new String(bytes);
        if (message.equals("HEARTBEAT")) {
            out.add(new HeartbeatMessage());
        }
    }
}
