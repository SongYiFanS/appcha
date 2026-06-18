package cn.ijiami.job.task.service;

import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.task.entity.ZySdsCompanyPriority;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 爬虫企业数据采集优先级表 服务类
 * </p>
 *
 * @author dds
 * @since 2025-07-25
 */
public interface IZySdsCompanyPriorityService extends IService<ZySdsCompanyPriority> {
    // 基于企业编号新增一条数据
    void addZySdsCompanyPriority(EsCompanyInfo esCompanyInfo);
}
