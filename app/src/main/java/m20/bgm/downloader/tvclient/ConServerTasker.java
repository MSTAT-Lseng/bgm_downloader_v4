package m20.bgm.downloader.tvclient;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ConServerTasker extends Thread {

    /**
     * 服务器Socket对象
     */
    private ServerSocket server = null;

    /**
     * 端口
     */
    public static final int PORT = 42537;

    /**
     * 读写Buffer
     */
    private BufferedReader reader;
    private BufferedWriter writer;

    /**
     * 主线程Handler
     */
    private final Handler handler;

    /**
     * 标识
     */
    public static final int SERVER_TAG = 114514;
    public static final String MSG_KEY = "bgmdowntv_server";

    public ConServerTasker(Handler handler) throws IOException {
        this.handler = handler;
        createSocket();
    }

    /**
     * 创建ServerSocket
     */
    private void createSocket() throws IOException {
        server = new ServerSocket(PORT, 100);
    }

    @Override
    public void run() {
        Socket client;
        String text;
        try {
            //死循环监听
            while (true) {
                //响应客户端连接请求
                client = responseSocket();
                while (true) {
                    //接收客户端发送的消息
                    text = receiveMsg(client);
                    //显示消息结果
                    makeTips(text);
                    break;
                }
                closeSocket(client);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 关闭连接及缓存
     *
     * @param client
     */
    private void closeSocket(Socket client) throws IOException {
        reader.close();
        // writer.close();
        client.close();
    }

    /**
     * 发送消息到客户端
     *
     * @param client
     * @param text
     */
    private void sendMsg(Socket client, String text) throws IOException {
        writer = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));
        writer.write(text);
        writer.flush();//发送
    }

    /**
     * 提示
     *
     * @param text
     */
    private void makeTips(String text) {
        Message msg = new Message();
        Bundle bundle = new Bundle();
        bundle.putString(ConServerTasker.MSG_KEY, text);
        msg.setData(bundle);
        msg.what = SERVER_TAG;
        handler.sendMessage(msg);
    }

    private String receiveMsg(Socket client) throws IOException {
        reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
        String result = reader.readLine();
        return result;
    }

    private Socket responseSocket() throws IOException {
        return server.accept();
    }
}
