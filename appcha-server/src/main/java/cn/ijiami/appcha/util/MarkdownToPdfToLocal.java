package cn.ijiami.appcha.util;

import cn.ijiami.appcha.service.IFileService;
import cn.ijiami.common.vo.FileVO;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStream;

/*** @ClassName MarkdownToPdfToLocal
 * @Description TODO
 * @Author dds
 * @Date 2025/9/19 10:56
 */
@Slf4j
@Component
public class MarkdownToPdfToLocal {

    @Autowired
    private HttpUtil httpUtil;

    @Autowired
    private IFileService fileService;

    @Value("${markdown-to-pdf.url:http://appcha-documents-tools:3000/mdToPDF}")
    private String markdownToPdfUrl;

    public String convertMarkdownToPdf(String content, String name,Long createTime) throws Exception {
        // 参数校验
        if (StringUtils.isEmpty(content) || StringUtils.isEmpty(name)) {
            throw new IllegalArgumentException("报告内容或名称不能为空");
        }

        Response response = null;
        InputStream inputStream = null;
        try {
            // 发送请求转换 Markdown 到 PDF
            response = httpUtil.postJsonForFile(markdownToPdfUrl,
                    ImmutableMap.of("content", content, "createTime", createTime));

            // 检查响应是否成功
            if (!response.isSuccessful()) {
                throw new IOException("请求转换服务失败，状态码: " + response.code());
            }

            // 获取响应头中的长度信息
            String lengthHeader = response.header("Content-Length");
            long fileSize = 0L;
            if (StringUtils.isNotEmpty(lengthHeader)) {
                fileSize = Long.parseLong(lengthHeader);
            }

            // 获取响应体的输入流
            inputStream = response.body().byteStream();

            // 构造文件对象并上传
            FileVO fileVO = new FileVO();
            fileVO.setInputStream(inputStream);
            fileVO.setFileExtName("pdf");
            String filePath = name + ".pdf";
            fileVO.setFileName(filePath);
            fileVO.setFileSize(fileSize);

            FileVO fileVONew = fileService.upload(fileVO);
            if (fileVONew == null || StringUtils.isEmpty(fileVONew.getFileUrl())) {
                throw new RuntimeException("文件上传失败，返回URL为空");
            }

            return fileVONew.getFileUrl();
        } catch (Exception e) {
            log.error("转换或上传PDF文件失败", e);
            throw e;
        } finally {
            // 确保资源被释放
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException ignored) {
                }
            }
            if (response != null) {
                response.close();
            }
        }
    }

}
