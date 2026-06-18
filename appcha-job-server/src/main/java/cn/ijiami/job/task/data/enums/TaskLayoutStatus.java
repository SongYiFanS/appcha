package cn.ijiami.job.task.data.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/*** @ClassName TaskLayoutStatus
 * @Description TODO
 * @Author dds
 * @Date 2025/7/25 10:07
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum TaskLayoutStatus {
    DRAFT(-1, "草稿"),
    WAITING(0, "待执行"),
    RUNNING(1, "执行中"),
    SUCCESS(2, "成功"),
    FAILED(3, "失败"),
    ;
    @EnumValue
    private Integer status;

    private String desc;

}
