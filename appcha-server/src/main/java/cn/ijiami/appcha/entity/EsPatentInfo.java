package cn.ijiami.appcha.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author syf
 * @date 2026-3-16 15:43
 */

public class EsPatentInfo {

    /**
     * 专利名称
     */
    @JsonProperty("name")
    private String name;

    /**
     * 专利类型
     */
    @JsonProperty("patent_type")
    private String patentType;

    /**
     * 公告日期
     */
    @JsonProperty("publication_time")
    private String publicationTime;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPatentType() {
        return patentType;
    }

    public void setPatentType(String patentType) {
        this.patentType = patentType;
    }

    public String getPublicationTime() {
        return publicationTime;
    }

    public void setPublicationTime(String publicationTime) {
        this.publicationTime = publicationTime;
    }
}
