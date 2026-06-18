package cn.ijiami.common.vo.company.detail;

import lombok.Data;

import java.util.List;

/**
 * 行业最优
 */
@Data
public class IndustryBestDataVo {
    private String label;
    private List<Double> data;
}
