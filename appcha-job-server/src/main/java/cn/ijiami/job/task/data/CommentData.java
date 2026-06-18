package cn.ijiami.job.task.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

/*** @ClassName CommentData
 * @Description 爬取评论的数据
 * @Author dds
 * @Date 2025/7/30 14:22
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentData implements Serializable {
    /**
     * 企业id
     */
    private String enterpriseId;

    /**
     * 企业名称
     */
    private String enterpriseName;

    /**
     * 渠道-app列表
     */
    private Map<String, Set<String>> channel_list;
}
