package cn.ijiami.job.dto;

import java.util.List;

/**
 * 类型分组结果
 */
public class TypeGroup {
    private List<String> recentYearIds;    // 近一年的id列表
    private List<String> otherIds;         // 其他时间的id列表
    
    public TypeGroup(List<String> recentYearIds, List<String> otherIds) {
        this.recentYearIds = recentYearIds;
        this.otherIds = otherIds;
    }
    
    public List<String> getRecentYearIds() {
        return recentYearIds;
    }
    
    public List<String> getOtherIds() {
        return otherIds;
    }
    
    @Override
    public String toString() {
        return "TypeGroup{recentYearIds=" + recentYearIds + ", otherIds=" + otherIds + "}";
    }
}
