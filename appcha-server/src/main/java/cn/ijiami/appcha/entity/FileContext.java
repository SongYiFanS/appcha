package cn.ijiami.appcha.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class FileContext implements Serializable {
    private String filePath;
    private String type;
    private int diskHoldSize;
}
