package cn.ijiami.appcha.config;

import cn.ijiami.appcha.entity.FileContext;
import cn.ijiami.appcha.service.IFileService;
import cn.ijiami.appcha.service.impl.DefaultFileService;
import cn.ijiami.appcha.service.impl.DefaultNewFastDfsFileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IjiamiFileConfig {

    @Value("${ijiami.framework.file.path:/opt/appcha}")
    private String filePath;
    @Value("${ijiami.framework.file.uploadType:fdfs}")
    private String uploadType;
    @Value("${ijiami.framework.file.diskHoldSize:1000}")
    private Integer diskHoldSize;

    public IjiamiFileConfig() {
    }

    @Bean
    @ConditionalOnMissingBean
    public IFileService fileService() {
        FileContext fileContext = new FileContext();
        fileContext.setFilePath(filePath);
        fileContext.setType(uploadType);
        fileContext.setDiskHoldSize(diskHoldSize);
        String fdfs = "fdfs";
        if (fdfs.equals(uploadType.toLowerCase())) {
            fileContext.setFilePath("");
            return new DefaultNewFastDfsFileService(fileContext);
        } else {
            return new DefaultFileService(fileContext);
        }
    }
}
