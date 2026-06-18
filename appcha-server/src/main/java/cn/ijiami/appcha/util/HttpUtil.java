package cn.ijiami.appcha.util;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
/**
 * @ClassName HttpUtil
 * @Description HTTP工具类，提供POST请求方法
 * @Author dds
 * @Date 2025/9/19 10:03
 */
@Slf4j
@Component
public class HttpUtil {
    private OkHttpClient client;

    @PostConstruct
    public void init(){
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    private final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");
    private final MediaType FORM = MediaType.get("application/x-www-form-urlencoded; charset=utf-8");

    /**
     * 发送POST请求，参数为Map，将自动转换为JSON格式
     *
     * @param url  请求地址
     * @param params Map格式的参数
     * @return 响应结果
     * @throws IOException IO异常
     */
    public String postJson(String url, Map<String, Object> params) throws IOException {
        String json = JSON.toJSONString(params);
        RequestBody body = RequestBody.create(json, JSON_MEDIA_TYPE);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();
        try (Response response = client.newCall(request).execute()) {
            return response.body() != null ? response.body().string() : null;
        }
    }

    /**
     * 发送POST请求，参数为Map，将自动转换为JSON格式，返回文件流
     *
     * @param url  请求地址
     * @param params Map格式的参数
     * @return 响应的文件流
     * @throws IOException IO异常
     */
    public Response postJsonForFile(String url, Map<String, Object> params) throws IOException {
        String json = JSON.toJSONString(params);
        RequestBody body = RequestBody.create(json, JSON_MEDIA_TYPE);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();
        Response response = client.newCall(request).execute();
        if (response.body() != null) {


            //return response.body().byteStream();
            return response;
        }
        throw new IOException("Response body is null");
    }

    /**
     * 将输入流保存到指定文件
     *
     * @param inputStream 输入流
     * @param filePath    文件路径
     * @throws IOException IO异常
     */
    public void saveToFile(InputStream inputStream, String filePath) throws IOException {
        try (BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(filePath))) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }

    /**
     * 发送POST请求，参数为表单数据
     *
     * @param url    请求地址
     * @param params 表单参数
     * @return 响应结果
     * @throws IOException IO异常
     */
    public String postForm(String url, Map<String, String> params) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        RequestBody body = RequestBody.create(sb.toString(), FORM);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();
        try (Response response = client.newCall(request).execute()) {
            return response.body() != null ? response.body().string() : null;
        }
    }

    /**
     * 发送POST请求，参数为自定义请求体
     *
     * @param url  请求地址
     * @param body 请求体
     * @return 响应结果
     * @throws IOException IO异常
     */
    public String post(String url, RequestBody body) throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();
        try (Response response = client.newCall(request).execute()) {
            return response.body() != null ? response.body().string() : null;
        }
    }



    public void downloadFile(String url, Consumer<InputStream> inputStreamConsumer) throws IOException {
        // 1. 定义最大文件大小限制：50MB (100 * 1024 * 1024 字节)
        final long MAX_FILE_SIZE = 50 * 1024 * 1024;

        Request request = new Request.Builder()
                .url(url)
                .build();

        // 2. 使用 try-with-resources 确保 Response 一定会被关闭
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("下载失败 url: {}, 状态码: {}", url, response.code());
                throw new IOException("Download failed: " + response.code());
            }

            ResponseBody body = response.body();
            if (body == null) {
                throw new IOException("Response body is null");
            }

            // 3. 获取 Content-Length 进行大小校验（不会将文件加载到内存）
            long contentLength = body.contentLength();
            if (contentLength > MAX_FILE_SIZE) {
                log.error("文件过大，超出限制！URL: {}, 文件大小: {} MB", url, contentLength / 1024 / 1024);
                return;
            }

            // 4. 在 Response 还没关闭前，把 InputStream 交给调用方去处理
            try {
                inputStreamConsumer.accept(body.byteStream());
            } catch (Exception e) {
                log.error("文件流消费（业务处理）失败，URL: {}", url, e);
            }
        }
    }
}