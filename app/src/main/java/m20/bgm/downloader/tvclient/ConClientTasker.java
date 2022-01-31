package m20.bgm.downloader.tvclient;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;

public class ConClientTasker {
    private Socket socket = null;

    public ConClientTasker(String host, int port) throws IOException {
        socket = new Socket(host, port);
    }

    /**
     * 向服务器端发送消息
     *
     * @param msg
     * @throws IOException
     */
    public void sendMsg(String msg) throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        writer.write(msg);
        writer.flush();

        writer.close();
        socket.close();
    }

}
