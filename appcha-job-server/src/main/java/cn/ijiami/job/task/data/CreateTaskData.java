package cn.ijiami.job.task.data;

import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.entity.statistics.EsAppLifeIndex;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName CreateTaskData
 * @Description 创建任务的实体类
 * @Author dds
 * @Date 2025/7/31 15:48
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskData {
    /**
     * 公司信息
     */
    private EsCompanyInfo esCompanyInfo;

    /**
     * 需要清洗的app信息
     */
    private List<EsAppLifeIndex> cleanAppInfoList;

    private Integer parentTaskId;

    /**
     * 其他信息
     */
    private JSONObject otherData;
}
