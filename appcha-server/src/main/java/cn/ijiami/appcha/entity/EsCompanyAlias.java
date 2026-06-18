package cn.ijiami.appcha.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;

/**
 * @ClassName EsCompanyAlias
 * @Deacription 企业别名扩展
 * @Author GoldenStar
 * @Date 2020/12/8 16:27
 * @Version 1.0
 **/
public class EsCompanyAlias {

    @ApiModelProperty("id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty("name")
    @JsonProperty("name")
    private String name;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
