package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.FileContext;
import cn.ijiami.appcha.util.NewFastDfsClientUtil;
import cn.ijiami.common.vo.FileVO;
import cn.ijiami.framework.kit.utils.FileUtil;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.core.util.StrUtil;
import cn.zyn.framework.core.util.StringUtil;
import cn.zyn.framework.core.util.UuidUtil;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.csource.fastdfs.FileInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import sun.misc.BASE64Encoder;

import java.io.InputStream;

public class DefaultNewFastDfsFileService extends AbstractFileService {
    private static final Logger LOG = LoggerFactory.getLogger(DefaultNewFastDfsFileService.class);
    @Autowired
    private NewFastDfsClientUtil fastDfsClientUtil;

    public DefaultNewFastDfsFileService(FileContext fileContext) {
        super(fileContext);
    }

    public FileVO storeFile(FileVO fileVO) throws ServiceException {
        String fileName = fileVO.getFileName();
        String fileExtName = "";
        if (!StringUtil.isEmpty(fileName)) {
            fileExtName = fileName.substring(fileName.lastIndexOf(".") + 1).toUpperCase();
        }

        try {
            String filePath = this.fastDfsClientUtil.uploadFile(fileVO.getInputStream(), fileVO.getFileSize(), fileExtName);
            fileVO.setFilePath(filePath);
            fileVO.setFileUrl(filePath);
            fileVO.setFileKey(UuidUtil.uuid());
            fileVO.setRelativePath(filePath);
            fileVO.setFileExtName(fileExtName);
            return fileVO;
        } catch (Exception var8) {
            LOG.error("保存到fastdfs文件系统错误:", var8);
            throw new ServiceException(var8.getMessage());
        } finally {
            ;
        }
    }

    public FileVO findFile(String filePath) throws ServiceException {
        InputStream inputStream = null;
        FileVO fileVO = new FileVO();
        if (StringUtil.isEmpty(filePath)) {
            LOG.warn("文件路径不能为空");
        }

        FileInfo fileInfo = this.fastDfsClientUtil.getFileInfo(filePath);
        if (fileInfo == null) {
            return null;
        } else {
            inputStream = this.getFileStream(filePath);
            fileVO.setFileUrl(filePath);
            fileVO.setInputStream(inputStream);
            fileVO.setFileSize(fileInfo.getFileSize());
            if (!StrUtil.isNullStr(filePath)) {
                fileVO.setFileName(filePath);
            } else {
                fileVO.setFileName("fileName");
            }

            fileVO.setFileExtName((String)null);
            fileVO.setFileKey(UuidUtil.randomNumber());
            return fileVO;
        }
    }

    public boolean checkFileExist(String filePath) {
        boolean result = false;

        try {
            try {
                FileInfo fileInfo = this.fastDfsClientUtil.getFileInfo(filePath);
                if (fileInfo != null) {
                    result = true;
                }
            } catch (Exception var7) {
                LOG.error("fastdfs文件系统异常，", var7);
            }

            return result;
        } finally {
            ;
        }
    }

    public InputStream getFileStream(String filePath) {
        InputStream inputStream = null;

        try {
            try {
                byte[] bytes = this.fastDfsClientUtil.downloadBytes(filePath);
                inputStream = FileUtil.byte2InputStream(bytes);
            } catch (Exception var7) {
                LOG.error("文件读取异常", var7);
            }

            return inputStream;
        } finally {
            ;
        }
    }

    public String getFileBase64(String logoPath) {
        String base64Str = "";
        String group = "group";
        if (StringUtils.isNotBlank(logoPath) && logoPath.startsWith(group)) {
            byte[] bytes = this.fastDfsClientUtil.downloadBytes(logoPath);
            if (!ArrayUtils.isEmpty(bytes)) {
                BASE64Encoder encoder = new BASE64Encoder();
                base64Str = encoder.encode(bytes);
            }
        }

        return base64Str;
    }
}
