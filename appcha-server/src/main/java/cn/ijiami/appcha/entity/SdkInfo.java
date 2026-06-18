package cn.ijiami.appcha.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * @author dzy
 */
public class SdkInfo {

    @JsonProperty(value = "package_names")
    private List<String> packageNames;

    @JsonProperty(value = "type_name")
    private String typeName;

    @JsonProperty(value = "id")
    private Integer id;

    public List<String> getPackageNames() {
        return packageNames;
    }

    public void setPackageNames(List<String> packageNames) {
        this.packageNames = packageNames;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
