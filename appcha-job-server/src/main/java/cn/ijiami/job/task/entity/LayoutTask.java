package cn.ijiami.job.task.entity;

import cn.ijiami.job.task.data.TaskLayout;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 任务功能列表
 * </p>
 *
 * @author dds
 * @since 2025-07-23
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "layout_task", autoResultMap = true)
public class LayoutTask implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 任务指令
     */
    private String taskInstruction;

    /**
     * 任务类型
     */
    private TaskType taskType;

    /**
     * 任务的业务编码
     */
    private String taskBusinessCode;

    /**
     * 1: INIT/2:RUN/3:FAIL/4:SUSS
     */
    private TaskStatus taskStatus;

    /**
     * 任务编排 编排的是指令
     */
    @TableField(value = "task_layout", typeHandler = FastjsonTypeHandler.class)
    private List<TaskLayout> taskLayout;

    /**
     * 日志
     */
    private String runLog;

    /**
     * 父任务的id
     */
    private Integer parentTaskId;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 是否需要轮询结果
     */
    private PollTaskResult pollTaskResult;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
