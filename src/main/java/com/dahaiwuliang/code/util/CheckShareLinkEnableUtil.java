package com.dahaiwuliang.code.util;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;

public class CheckShareLinkEnableUtil {
    static CloseableHttpClient httpClient = HttpClients.createDefault();

    public static boolean check(String link) throws IOException{
        HttpGet httpGet = new HttpGet(link);
        /**
         * 这个信息通常由以下几部分构成：
         * 浏览器名称和版本、操作系统和版本、设备类型、渲染引擎和版本
         * 服务器通常使用 “User-Agent” 的值来确定如何最好地向客户端提供内容。
         * 例如，如果 “User-Agent” 表示请求来自移动设备，服务器可能会选择发送适合在较小屏幕上查看的版本的网页。
         */
        httpGet.setHeader("User-Agent","Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:50.0) Gecko/20100101 Firefox/50.0");
        /**
         * CloseableHttpResponse 是 Apache HttpClient 库中的一个接口，它表示一个 HTTP 响应。这个接口扩展了 HttpResponse 接口，并添加了一个 close 方法，用于关闭响应并释放与之关联的系统资源。
         *
         * 这行代码执行了一个 HTTP GET 请求，并将响应存储在 response 对象中。httpClient.execute(httpGet) 方法会阻塞，直到它接收到响应或发生错误。
         *
         * httpGet 对象是一个 HttpGet 实例，它表示一个 HTTP GET 请求。httpClient.execute(httpGet) 方法会发送这个请求到服务器，并返回一个 CloseableHttpResponse 对象，该对象包含了服务器的响应。
         *
         * 在 execute 方法执行后，httpGet 对象本身不会发生变化，但 response 对象会被初始化为新的 CloseableHttpResponse 实例，包含了服务器的响应信息。这些信息包括响应的状态行（例如 HTTP/1.1 200 OK）、响应头（例如 Content-Type: text/html）和响应体（即服务器返回的数据）。
         */
        CloseableHttpResponse response = httpClient.execute(httpGet);
        //获取响应的实体,HTTP 响应的实体通常包含服务器返回的数据。返回的实体内容通常是网页的 HTML 源代码
        HttpEntity entity = response.getEntity();
        //读取实体的内容并将其转换为 UTF-8 编码的字符串。contains方法简单粗暴检查源代码中是否存在百度网盘的特殊字符串
        String result = EntityUtils.toString(entity,"UTF-8");
        if (result.contains("请输入提取码")||result.contains("永久有效")){
            return true;
        }else {
            return false;
        }
    }
}
