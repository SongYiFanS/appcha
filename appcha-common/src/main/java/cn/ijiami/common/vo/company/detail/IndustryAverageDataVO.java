package cn.ijiami.common.vo.company.detail;

import lombok.Data;

import java.util.List;

@Data
public class IndustryAverageDataVO {
    private String label;
    private List<Double> data;
}
