package cn.ijiami.appcha.rest.user;

import cn.hutool.core.io.IoUtil;
import cn.ijiami.appcha.service.IFileService;
import cn.ijiami.appcha.service.impl.AbstractFileService;
import cn.ijiami.appcha.util.HttpUtil;
import cn.ijiami.framework.kit.utils.FileUtil;
import cn.zyn.framework.web.domain.OperateResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.AccessDeniedException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

@RestController
@RequestMapping({"/common/file"})
@Api(value = "/common/file", tags = {"通用文件服务"})
public class FileBaseController {
    private static final Logger LOG = LoggerFactory.getLogger(FileBaseController.class);
    @Autowired
    private IFileService defaultService;
    @Value("${file.upload-dir:/opt/}")
    private String fileUploadDir;
    @Autowired
    HttpUtil httpUtil;

    public FileBaseController() {
    }


    @ApiOperation(
            value = "根据文件路径查看文件",
            notes = "根据文件路径查看文件"
    )
    @GetMapping({"/viewFileByPath"})
    public void viewFileByPath(@RequestParam("fileUrl") String fileUrl, @RequestParam(value = "appType", required = false) Integer appType, HttpServletRequest request, HttpServletResponse response) {
        InputStream inputStream = null;
        LOG.debug("文件查看 viewFile fileUrl:" + fileUrl);
        response.setCharacterEncoding("UTF-8");
        if (FileUtil.isImage(fileUrl)) {
            response.setContentType("image/png");
        } else if (fileUrl.endsWith(".zip")) {
            response.setContentType("application/zip");
        } else if (fileUrl.toLowerCase().endsWith(".txt")) {
            response.setContentType("text/plain");
        } else {
            response.setContentType("application/x-download");
        }

        OutputStream out = null;
        String fileName = "";
        try {

            //判断fileUrl 是否是一个完整的url
            if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://")) {
                AtomicReference<InputStream> businessStreamRef = new AtomicReference<>();
                httpUtil.downloadFile(fileUrl, new Consumer<InputStream>() {
                    @Override
                    public void accept(InputStream networkStream) {
                        try {
                            // 将网络流的数据完全读取到内存字节数组中
                            byte[] fileBytes = IoUtil.readBytes(networkStream);
                            // 包装成 ByteArrayInputStream 交给外部
                            businessStreamRef.set(new ByteArrayInputStream(fileBytes));
                        } catch (Exception e) {
                            throw new RuntimeException("流读取或转换失败", e);
                        } finally {
                            // 在 finally 块中手动关闭资源，确保底层网络连接被释放
                            if (networkStream != null) {
                                try {
                                    networkStream.close();
                                } catch (IOException e) {
                                    // 记录关闭流时的异常
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                });
                inputStream = businessStreamRef.get();
            }
            if (inputStream != null) {
                response.addHeader("Content-Disposition", "attachment;filename=" + fileName);
                response.setHeader("x-frame-options", "SAMEORIGIN");
                //缓存一周
                response.setHeader("Cache-Control", "private;max-age=<604800>");
                out = response.getOutputStream();
                IOUtils.copy(inputStream, out);
                out.flush();
            } else {
                String[] names = fileUrl.split("\\.");
                int length = 2;
                if (names.length == length) {
                    fileName = names[1];
                }
                fileName = "file." + fileName;

                String filePath = ((AbstractFileService) defaultService).getFileContext().getFilePath() + fileUrl;

                LOG.debug("文件查看 ((AbstractFileService) defaultService).getFileContext().filePath:"
                        + ((AbstractFileService) defaultService).getFileContext().getFilePath());
                LOG.debug("文件查看 viewFile filePath:" + filePath);

                try {
                    if (!defaultService.checkFileExist(filePath)) {
                        //LOG.error("文件不存在");
                        //throw new AppchaAppletCustomException("文件不存在");
                        sendDefaultImage(response, appType);
                        return;
                    }
                } catch (Exception e) {
                    //throw new AppchaAppletCustomException(e.getMessage());
                    sendDefaultImage(response, appType);
                    return;
                }

                inputStream = defaultService.getFileStream(filePath);


                response.addHeader("Content-Disposition", "attachment;filename=" + fileName);
                response.setHeader("x-frame-options", "SAMEORIGIN");
                //缓存一周
                response.setHeader("Cache-Control", "private;max-age=<604800>");
                out = response.getOutputStream();

                IOUtils.copy(inputStream, out);
                out.flush();
            }
        } catch (IOException e) {
            //LOG.error("查看文件异常!错误原因" + e);
            //throw new ServiceException(FileErrorCode.UPLOAD_FILE_FAIL);
            //throw new AppchaAppletCustomException(e.getMessage());
            LOG.error("文件查看异常，返回默认图片: {}", e.getMessage(), e);
            sendDefaultImage(response, appType);
        } finally {
            // 关闭输出流
            IOUtils.closeQuietly(inputStream);
            IOUtils.closeQuietly(out);
        }

    }

    @ApiOperation(
            value = "根据文件路径查看文件",
            notes = "根据文件路径查看文件"
    )
    @GetMapping({"/viewFileBase64"})
    public OperateResult<String> viewFileBase64(@RequestParam("fileUrl") String fileUrl) {
        OperateResult result = new OperateResult();

        try {
            String fileBase64 = this.defaultService.getFileBase64(fileUrl);
            result.setData(fileBase64);
        } catch (Exception var4) {
            result.setSuccess(false);
            result.setErrorMsg(var4.getMessage());
        }

        return result;
    }


    @GetMapping("/downloadFile/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName, HttpServletRequest request) throws Exception{
        try {

            Path filePath = Paths.get(fileUploadDir).resolve(fileName).normalize();
            if (!filePath.startsWith(Paths.get(fileUploadDir).normalize())) {
                throw new AccessDeniedException("访问路径越界");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {

                String contentType = null;
                try{
                    contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
                }catch (IOException ex){
                    throw new IOException("MIME类型检测失败", ex);
                }
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                /**
                 *  inline   将文件内容直接显示在页面
                 *  attachment 弹出对话框让用户下载
                 */
                return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType + ";charset=UTF-8"))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);

            }
        }catch (Exception e){
            throw new Exception("File not found" + fileName);
        }
        return null;
    }

    private void sendDefaultImage(HttpServletResponse response,Integer appType) {
        String fileName = getDefaultImageFileName(appType);
        try (InputStream defaultImgStream = this.getClass().getClassLoader().getResourceAsStream(fileName);
             OutputStream out = response.getOutputStream()) {

            if (defaultImgStream != null) {
                response.setContentType("image/png");
                IOUtils.copy(defaultImgStream, out);
                out.flush();
            } else {
                LOG.error("默认图片未找到，请检查路径！");
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "默认图片未找到");
            }

        } catch (IOException e) {
            LOG.error("返回默认图片失败: {}", e.getMessage(), e);
        }
    }
    private String getDefaultImageFileName(Integer appType) {
        if (Objects.nonNull(appType)){
            return "static/fault_app_logo@2x.png";
        }
        return "static/default.png";
    }
}
