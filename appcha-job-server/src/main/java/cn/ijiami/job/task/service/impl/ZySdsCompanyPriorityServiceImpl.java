package cn.ijiami.job.task.service.impl;

import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.task.entity.ZySdsCompanyPriority;
import cn.ijiami.job.task.mapper.ZySdsCompanyPriorityMapper;
import cn.ijiami.job.task.service.IZySdsCompanyPriorityService;
import cn.ijiami.job.util.DateTimeUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


/**
 * <p>
 * 爬虫企业数据采集优先级表 服务实现类
 * </p>
 *
 * @author dds
 * @since 2025-07-25
 */
@Service
public class ZySdsCompanyPriorityServiceImpl extends ServiceImpl<ZySdsCompanyPriorityMapper, ZySdsCompanyPriority> implements IZySdsCompanyPriorityService {

    @Override
    public void addZySdsCompanyPriority(EsCompanyInfo esCompanyInfo) {
        // string 转
        ZySdsCompanyPriority zySdsCompanyPriority = ZySdsCompanyPriority.builder()
                .companyName(esCompanyInfo.getName())
                .id(esCompanyInfo.getId())
                .priority(1)
                .downloadCount(esCompanyInfo.getSignNum())
                //.registrationDate(DateTimeUtils.string2LocalDateTime(esCompanyInfo.getRegistrationDate()))
                //.registrationCapital(Integer.parseInt(esCompanyInfo.getRegistrationCapital()))
                .task1(1)
                .task2(1)
                .task3(1)
                .task4(1)
                .task5(1)
                .task6(1).build();
        this.save(zySdsCompanyPriority);
    }
}
