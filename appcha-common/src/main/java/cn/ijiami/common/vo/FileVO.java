package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.InputStream;
import java.io.Serializable;
import java.util.Map;

@Data
public class FileVO implements Serializable {
    @ApiModelProperty("加密文件名称")
    private String fileName;
    @ApiModelProperty("真实文件名称")
    private String realFileName;
    @ApiModelProperty("文件根目录")
    private String filePath;
    @ApiModelProperty("文件key")
    private String fileKey;
    @ApiModelProperty("文件扩展名称")
    private String fileExtName;
    @ApiModelProperty("文件路径")
    private String fileUrl;
    @ApiModelProperty("文件相对于上传文件夹的相对路径")
    private String relativePath;
    @ApiModelProperty("目录")
    private String bucketName;
    @ApiModelProperty("文件服务器配置文件集合")
    private Map<String, Object> params;
    @ApiModelProperty("文件流")
    private InputStream inputStream;
    @ApiModelProperty("文件尺寸")
    private Long fileSize;
}
