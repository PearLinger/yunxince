package com.yunxince.intelligentsoul.netty;
import com.yunxince.intelligentsoul.netty.encoder.HeartbeatMessageEncoder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import java.util.concurrent.TimeUnit;


public class HeartbeatClient {

    private final String host;
    private final int port;
    private final Bootstrap bootstrap;
    private Channel channel;
    private EventLoopGroup group;

    public HeartbeatClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.bootstrap = new Bootstrap();
        this.group = new NioEventLoopGroup();
        this.bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.TCP_NODELAY, true) // 关闭 Nagle 算法
                .option(ChannelOption.SO_KEEPALIVE, true) // 启用 TCP 保活机制
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    public void initChannel(SocketChannel ch) throws Exception {
                        ch.pipeline()
                                .addLast(new LengthFieldBasedFrameDecoder(1024, 0, 4, 0, 4))
                                .addLast(new LengthFieldPrepender(4))
                                .addLast(new HeartbeatMessageEncoder())
                                .addLast(new IdleStateHandler(0, 5, 0, TimeUnit.SECONDS))
                                .addLast(new HeartbeatClientHandler(HeartbeatClient.this));
                    }
                });
    }

    public void run() throws Exception {
        connect();
    }

    public void connect() {
        ChannelFuture future = bootstrap.connect(host, port);
        future.addListener((ChannelFutureListener) f -> {
            if (f.isSuccess()) {
                channel = f.channel();
                System.out.println("已连接到服务器: " + channel.remoteAddress());
            } else {
                System.out.println("连接失败，将在 5 秒后重试...");
                f.channel().eventLoop().schedule(this::connect, 5, TimeUnit.SECONDS);
            }
        });
    }

    public void stop() {
        if (channel!= null) {
            channel.close();
        }
        if (group!= null) {
            group.shutdownGracefully();
        }
    }

    public static void main(String[] args) throws Exception {
        String host = "localhost";
        int port = 8080;
        HeartbeatClient client = new HeartbeatClient(host, port);
        try {
            client.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


class HeartbeatClientHandler extends ChannelInboundHandlerAdapter {
    private final HeartbeatClient client;

    public HeartbeatClientHandler(HeartbeatClient client) {
        this.client = client;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        System.out.println("已连接到服务器: " + ctx.channel().remoteAddress());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        System.out.println("连接已断开，尝试重连...");
        final EventLoop eventLoop = ctx.channel().eventLoop();
        eventLoop.schedule(() -> {
            try {
                client.connect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 1, TimeUnit.SECONDS);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (event.state() == IdleState.WRITER_IDLE) {
                // 发送心跳消息
                ctx.writeAndFlush(new HeartbeatMessage());
            }
        }
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof HeartbeatMessage) {
            System.out.println("收到服务器心跳回复: " + ctx.channel().remoteAddress());
        } else {
            // 处理其他消息
            ctx.fireChannelRead(msg);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
        ctx.close();
    }
}

