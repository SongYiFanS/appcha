package cn.ijiami.common.enums;

/*** @ClassName AppsSortType
 * @Description app的排序方式
 * @Author dds
 * @Date 2025/9/10 9:43
 */
public enum AppsSortType {
    // maxDownload/minDownload/maxUpdateTime/minUpdateTime
    MAX_DOWNLOAD("maxDownload"),
    MIN_DOWNLOAD("minDownload"),
    MAX_UPDATE_TIME("maxUpdateTime"),
    MIN_UPDATE_TIME("minUpdateTime");
    private String value;

    AppsSortType(String value) {
        this.value = value;
    }
}
