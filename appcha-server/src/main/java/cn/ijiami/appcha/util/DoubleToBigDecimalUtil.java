package cn.ijiami.appcha.util;

import java.math.BigDecimal;

import cn.hutool.core.util.NumberUtil;

public class DoubleToBigDecimalUtil {

	/**
	 * * 格式化 double 值为 BigDecimal： 1. 保留两位小数（四舍五入） 2. 如果小数部分为0，返回整数部分的 BigDecimal
	 * 
	 * @param value
	 * @return
	 */
	public static BigDecimal formatToBigDecimal(double value, int scale) {
		// 四舍五入保留两位小数
		BigDecimal result = NumberUtil.round(value, scale);

		// 检查小数部分是否为0
		if (result.scale() > 0 && result.stripTrailingZeros().scale() <= 0) {
			// 如果小数部分为0，返回整数部分
			return result.setScale(0);
		}
		return result;
	}
	
	
}
