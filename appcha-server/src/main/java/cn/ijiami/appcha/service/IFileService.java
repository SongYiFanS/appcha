package cn.ijiami.appcha.service;

import cn.ijiami.common.vo.FileVO;
import cn.zyn.framework.core.exception.ServiceException;

import javax.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;

public interface IFileService {
    FileVO upload(FileVO fileVO) throws Exception;

    FileVO download(String path) throws ServiceException;

    String encodeByAgent(String str, HttpServletRequest request) throws UnsupportedEncodingException;

    boolean checkFileExist(String filePath);

    InputStream getFileStream(String filePath);

    String getFileBase64(String filePath);
}
