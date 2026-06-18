package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.FileContext;
import cn.ijiami.appcha.util.DiskUtil;
import cn.ijiami.common.vo.FileVO;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.core.util.StringUtil;
import cn.zyn.framework.core.util.UuidUtil;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public class DefaultFileService extends AbstractFileService {
    private static final Logger LOG = LoggerFactory.getLogger(DefaultFileService.class);

    public DefaultFileService(FileContext fileContext) {
        super(fileContext);
    }

    public FileVO storeFile(FileVO fileVO) throws ServiceException {
        Long fileSize = fileVO.getFileSize();
        LOG.info("fileSize:" + fileSize);
        String fileurl = "";
        if (StringUtils.isNotEmpty(fileVO.getFilePath())) {
            fileurl = fileVO.getFilePath();
        } else {
            fileurl = this.fileContext.getFilePath();
        }

        LOG.info("storeFile fileURL:" + fileurl);
        if (StringUtil.isEmpty(fileurl)) {
            fileurl = System.getProperty("java.io.tmpdir");
        }

        if (fileSize != null && !DiskUtil.isDiskAvailable(fileSize, this.getFileContext().getDiskHoldSize(), fileurl)) {
            throw new ServiceException("磁盘空间不足，无法上传！");
        } else {
            if (StringUtil.isEmpty(fileVO.getBucketName())) {
                fileVO.setBucketName("/default/");
            }

            String bucketName = fileVO.getBucketName();
            if (!bucketName.endsWith("/")) {
                bucketName = bucketName + "/";
            }

            String dateStr = String.valueOf(System.currentTimeMillis());
            String fileName = fileVO.getFileName();
            String str = ".";
            String path;
            String relativePath;
            if (fileName.contains(str)) {
                int index = fileName.lastIndexOf(str);
                path = fileName.substring(0, index);
                relativePath = fileName.substring(index);
                fileName = path + dateStr + relativePath;
            } else {
                fileName = fileName + dateStr;
            }

            OutputStream outputStream = null;
            path = fileurl + bucketName;
            relativePath = bucketName + fileName;
            String pathName = path + fileName;
            LOG.debug("storeFile relativePath:" + relativePath);
            String fileExtName = "";
            if (!StringUtil.isEmpty(fileName)) {
                fileExtName = fileName.substring(fileName.lastIndexOf(str) + 1).toUpperCase();
            }

            File file = new File(path);

            try {
                if (!file.exists()) {
                    file.mkdirs();
                }

                file = new File(pathName);
                if (!file.exists()) {
                    file.createNewFile();
                }

                outputStream = new FileOutputStream(file);
                IOUtils.copy(fileVO.getInputStream(), outputStream);
                fileVO.setFilePath(pathName);
                fileVO.setFileUrl(fileurl);
                fileVO.setFileKey(UuidUtil.uuid());
                fileVO.setRelativePath(relativePath);
                fileVO.setFileExtName(fileExtName);
            } catch (FileNotFoundException var19) {
                LOG.error("outputStream不能为空", var19);
                throw new ServiceException(var19.getMessage());
            } catch (IOException var20) {
                LOG.error("读取文件信息错误:IOException:", var20);
                if (file.exists()) {
                    file.delete();
                }

                throw new ServiceException(var20.getMessage());
            } finally {
                IOUtils.closeQuietly(fileVO.getInputStream());
                IOUtils.closeQuietly(outputStream);
            }

            return fileVO;
        }
    }

    public FileVO findFile(String filePath) throws ServiceException {
        InputStream inputStream = null;
        FileVO fileVO = new FileVO();
        if (StringUtil.isEmpty(filePath)) {
            LOG.warn("文件路径不存在");
        }

        String fileurl = this.fileContext.getFilePath();
        if (StringUtil.isEmpty(fileurl)) {
            fileurl = System.getProperty("java.io.tmpdir");
        }

        fileurl = fileurl + filePath;
        File file = new File(fileurl);
        String fileName = file.getName();
        String fileExtName = fileName.substring(fileName.lastIndexOf(".") + 1).toUpperCase();

        try {
            inputStream = new BufferedInputStream(new FileInputStream(file.getPath()));
            fileVO.setFileUrl(filePath);
            fileVO.setInputStream(inputStream);
            fileVO.setFileName(fileName);
            fileVO.setFileExtName(fileExtName);
            fileVO.setFileKey(UuidUtil.randomNumber());
        } catch (FileNotFoundException var12) {
            LOG.error("文件读取异常", var12);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }

        return fileVO;
    }

    public boolean checkFileExist(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }

    public InputStream getFileStream(String filePath) {
        FileInputStream inputStream = null;

        try {
            inputStream = new FileInputStream(filePath);
        } catch (Exception var4) {
            LOG.error("文件读取异常", var4);
        }

        return inputStream;
    }
}
