package cn.ijiami.appcha.util;

import com.github.tobato.fastdfs.domain.fdfs.StorePath;
import com.github.tobato.fastdfs.domain.proto.storage.DownloadByteArray;
import com.github.tobato.fastdfs.service.FastFileStorageClient;
import org.csource.fastdfs.FileInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Set;

@Component
public class NewFastDfsClientUtil {
    private static final Logger LOG = LoggerFactory.getLogger(NewFastDfsClientUtil.class);
    @Autowired
    private FastFileStorageClient storageClient;

    public NewFastDfsClientUtil() {
    }

    public String uploadFile(InputStream inputStream, long fileSize, String fileExtName) {
        String result = null;

        try {
            StorePath storePath = this.storageClient.uploadFile(inputStream, fileSize, fileExtName, (Set)null);
            if (null != storePath) {
                result = storePath.getGroup() + "/" + storePath.getPath();
            }
        } catch (Exception var7) {
            LOG.error("上传文件失败", var7);
        }

        return result;
    }

    public byte[] downloadBytes(String fileUrl) {
        Object b = null;

        try {
            String group = fileUrl.substring(0, fileUrl.indexOf("/"));
            String path = fileUrl.substring(fileUrl.indexOf("/") + 1);
            DownloadByteArray downloadByteArray = new DownloadByteArray();
            byte[] bytes = (byte[])this.storageClient.downloadFile(group, path, downloadByteArray);
            return bytes;
        } catch (Exception var7) {
            LOG.error("下载文件失败", var7);
            return (byte[])b;
        }
    }

    public void deleteFile(String storagePath) {
        try {
            StorePath storePath = StorePath.parseFromUrl(storagePath);
            this.storageClient.deleteFile(storePath.getGroup(), storePath.getPath());
        } catch (Exception var3) {
            LOG.error("删除文件失败", var3);
        }

    }

    public FileInfo getFileInfo(String remoteFileName) {
        FileInfo info = null;

        try {
            StorePath storePath = StorePath.parseFromUrl(remoteFileName);
            com.github.tobato.fastdfs.domain.fdfs.FileInfo thisFile = this.storageClient.queryFileInfo(storePath.getGroup(), storePath.getPath());
            if (null != thisFile) {
                info = new FileInfo(thisFile.getFileSize(), (new Long(thisFile.getCreateTime())).intValue(), thisFile.getCrc32(), thisFile.getSourceIpAddr());
            }
        } catch (Exception var5) {
            LOG.error("获取文件失败" + var5.getMessage());
        }

        return info;
    }
}
