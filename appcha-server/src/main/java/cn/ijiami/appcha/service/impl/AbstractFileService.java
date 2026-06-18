package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.FileContext;
import cn.ijiami.appcha.service.IFileService;
import cn.ijiami.common.vo.FileVO;
import cn.zyn.framework.core.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public abstract class AbstractFileService implements IFileService {
    private static final Logger LOG = LoggerFactory.getLogger(AbstractFileService.class);
    protected FileContext fileContext;

    public AbstractFileService(FileContext fileContext) {
        this.fileContext = fileContext;
    }

    public FileVO upload(FileVO fileVO) throws Exception {
        this.beforeUpload(fileVO);
        this.storeFile(fileVO);
        this.complate(fileVO);
        return fileVO;
    }

    public FileVO download(String path) throws ServiceException {
        FileVO fileVO = this.findFile(path);
        return fileVO;
    }

    public void beforeUpload(FileVO fileVO) {
        LOG.info("开始上传文件:" + fileVO.getFileName());
    }

    public abstract FileVO storeFile(FileVO fileVO) throws Exception;

    public abstract FileVO findFile(String fileKey) throws ServiceException;

    public void complate(FileVO fileVO) {
        LOG.info("执行完成");
    }

    public FileContext getFileContext() {
        return this.fileContext;
    }

    public void setFileContext(FileContext fileContext) {
        this.fileContext = fileContext;
    }

    public String encodeByAgent(String str, HttpServletRequest request) throws UnsupportedEncodingException {
        String userAgent = request.getHeader("USER-AGENT");
        String msie = "MSIE";
        if (StringUtils.countOccurrencesOf(userAgent, msie) <= 0 && StringUtils.countOccurrencesOf(userAgent, "like Gecko") <= 0) {
            String mozilla = "Mozilla";
            if (StringUtils.countOccurrencesOf(userAgent, mozilla) > 0) {
                str = new String(str.getBytes("UTF-8"), "ISO8859-1");
            } else {
                str = URLEncoder.encode(str, "UTF8");
            }
        } else {
            str = URLEncoder.encode(str, "UTF8");
        }

        return str;
    }

    public String getFileBase64(String filePath) {
        return null;
    }
}
