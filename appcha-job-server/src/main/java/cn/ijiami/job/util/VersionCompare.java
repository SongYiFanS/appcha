package cn.ijiami.job.util;

import java.util.ArrayList;

import org.apache.commons.lang3.StringUtils;

import com.google.common.base.Splitter;


/**
 * @author zhangheng
 */
public class VersionCompare {

	/**
	 * 对比两值大小
	 * 
	 * @param v1
	 * @param v2
	 * @return
	 */
	public static int compare(String v1, String v2) {
		if(StringUtils.isBlank(v1) && StringUtils.isBlank(v2)) {
			return 0;
		}
		if(StringUtils.isBlank(v1)) {
			return -1;
		}
		if(StringUtils.isBlank(v2)) {
			return 1;
		}
		ArrayList<String> v1List = new ArrayList<>(Splitter.on(".").splitToList(v1));
		ArrayList<String> v2List = new ArrayList<>(Splitter.on(".").splitToList(v2));
		long v1Sum = 0, v2Sum = 0;
		int v1Size = v1List.size(),v2Size = v2List.size();
		int size = v1Size > v2Size ? v1Size : v2Size;
		
		for(int i = 0; i < size; i++) {
			if(i < v1Size) {
				String string = v1List.get(i);
				v1Sum = getCharSum(string);
			}
			if(i < v2Size) {
				String string = v2List.get(i);
				v2Sum = getCharSum(string);
			}
			if (v1Sum < v2Sum) {
				return -1;
			}else if (v1Sum > v2Sum) {
	        	return 1;
	        }else {
	        	v1Sum = 0;
	        	v2Sum = 0;
	            continue;
	        }
		}
		return 0;
	}
	
	
	
	private static int getCharSum(String str){
		int length = str.length(),sum = 0;
		char c = '0';
		for(int i = 0;i < length;i++) {
			c = str.charAt(i);
			//c-‘0’表示两者的ASCLL差值
			if (c >= '0' && c <= '9') {
				sum = sum * 10 + (c - '0');
			}
		}
        return sum;
	}
	
}
