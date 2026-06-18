package cn.ijiami.job.reflect;

import cn.ijiami.job.mapper.armp.channel.ChannelInfoMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class GlobalChannelCacheData implements ApplicationRunner {

    public static Long allChannelCount = 0L;

    @Autowired
    private ChannelInfoMapper channelInfoMapper;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        QueryWrapper queryWrapper = new QueryWrapper();
        allChannelCount = channelInfoMapper.selectCount(queryWrapper);
    }

    /**
     * 定时刷新全局变量中的值
     */
//    @Scheduled(cron = "0 0 0 * * ?")
    public void scheduleTask(){
        QueryWrapper queryWrapper = new QueryWrapper();
        allChannelCount = channelInfoMapper.selectCount(queryWrapper);
    }
}
