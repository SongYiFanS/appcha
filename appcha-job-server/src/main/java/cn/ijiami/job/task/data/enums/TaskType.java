package cn.ijiami.job.task.data.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/*** @ClassName TaskType
 * @Description 任务类型
 * @Author dds
 * @Date 2025/7/31 16:07
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum TaskType {
    // 0全局任务,1子任务
    GLOBAL(0, "全局任务"),
    SUB(1, "子任务");

    @EnumValue
    private Integer status;

    private String desc;

}
