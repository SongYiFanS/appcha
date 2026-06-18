package cn.ijiami.job.task.data.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/*** @ClassName PollTaskResult
 * @Description TODO
 * @Author dds
 * @Date 2025/7/31 16:02
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PollTaskResult {
    POLL(0, "需要轮询"),
    NO_POLL(1, "不需要轮询"),
    ;
    @EnumValue
    private Integer status;

    private String desc;
}
