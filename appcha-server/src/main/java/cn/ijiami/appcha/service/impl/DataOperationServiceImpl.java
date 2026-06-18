package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.doris.AppchaChannelDownloads;
import cn.ijiami.appcha.service.DataOperationService;
import cn.ijiami.appcha.writer.DorisJdbcWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author syf
 * @date 2025-11-12 14:27
 */

@Service
public class DataOperationServiceImpl implements DataOperationService {

    @Autowired
    private DorisJdbcWriter dorisJdbcWriter;

    private final Map<String, String> channelMap = new HashMap<String, String>(){{
        put("1","应用宝"); put("2","荣耀"); put("3","APK下载"); put("4","小米应用商店");
        put("36","华为应用商店"); put("60 ","OPPO软件商店"); put("65","vivo应用商店"); put("422","AppStore");
    }};

    @Override
    public Boolean recordDownload(String channelId) {
        if (channelMap.get(channelId) == null || !channelMap.containsKey(channelId)){
            return false;
        }
        AppchaChannelDownloads appchaChannelDownloads = new AppchaChannelDownloads();
        appchaChannelDownloads.setChannelId(channelId);
        appchaChannelDownloads.setChannelName(channelMap.get(channelId));
        appchaChannelDownloads.setEveryDay(LocalDate.now());
        appchaChannelDownloads.setTotalDownloadCount(1);
        dorisJdbcWriter.batchInsert(Collections.singletonList(appchaChannelDownloads));
        return true;
    }
}
