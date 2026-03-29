package com.yunxince.intelligentsoul.netty.encoder;

import com.yunxince.intelligentsoul.netty.HeartbeatMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/20 0:20
 */

public class HeartbeatMessageEncoder extends MessageToByteEncoder<HeartbeatMessage> {
    @Override
    protected void encode(ChannelHandlerContext ctx,HeartbeatMessage msg,ByteBuf out) throws Exception {
        // 这里可以根据 HeartbeatMessage 的结构将其编码为字节数组
        // 例如，简单的实现如下
        out.writeBytes("HEARTBEAT".getBytes());
    }
}