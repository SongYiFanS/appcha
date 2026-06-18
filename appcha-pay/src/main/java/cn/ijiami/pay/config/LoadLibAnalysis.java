package cn.ijiami.pay.config;

import lombok.extern.slf4j.Slf4j;

import java.io.*;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2022年6月1日 17:33:04
 */
@Slf4j
public class LoadLibAnalysis {

    public static  String loadFile(String path,String fileName) throws IOException {
//        String path =  StringUtils.isNotBlank(WxPayProperties.getPrivateKeyPath())?WxPayProperties.getPrivateKeyPath() :System.getProperty("user.dir") + File.separator+"tools";
        String saveFilePath = path+File.separator + fileName;
        return  downResourcesFile(saveFilePath,fileName);
    }

    public static String downResourcesFile(String saveFilePath,String findFileName) throws IOException{
        InputStream in = null;
        BufferedInputStream reader = null;
        FileOutputStream writer = null;
        File extractedLibFile = new File(saveFilePath);
        if (extractedLibFile.exists()) {
//            if(extractedLibFile.delete()){
//                log.info("删除文件成功:"+saveFilePath);
//            }
            return extractedLibFile.getPath();
        }else{
            createFile(extractedLibFile);
        }
        try {
            in = LoadLibAnalysis.class.getClassLoader().getResourceAsStream(findFileName);
            reader = new BufferedInputStream(in);
            writer = new FileOutputStream(extractedLibFile);
            //定义字节数组存储读取内容
            byte[] buffer = new byte[1024];
            int i = -1;//读取到的字节个数
            while ((i = reader.read(buffer)) != -1) {
                writer.write(buffer, 0, i);
                writer.flush();
            }
        } catch (IOException e) {
            log.error("加载文件",e);
        } finally {
            if (writer != null) {
                writer.close();
            }
            if (reader != null) {
                reader.close();
            }
            if (in != null) {
                in.close();
            }
        }
        return extractedLibFile.getPath();
    }

    /**
     * 判断文件是否存在，不存在就创建
     * @param file
     */
    public static void createFile(File file) {
        if (!file.exists()) {
            log.info("File not exists, create it ...");
            //getParentFile() 获取上级目录(包含文件名时无法直接创建目录的)
            if (!file.getParentFile().exists()) {
                log.info("not exists");
                //创建上级目录
                file.getParentFile().mkdirs();
            }
            try {
                //在上级目录里创建文件
                boolean isCreate = file.createNewFile();
                if(!isCreate){
                    log.error("文件无法创建");
                }
            } catch (IOException e) {
                log.error("创建文件",e);
            }
        }
    }

    public static void loadLibFile(String path) {
        System.out.println("加载路径：" + path);
        System.load(path);
        System.out.println("读取完成");
    }
}
