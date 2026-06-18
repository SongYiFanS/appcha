package cn.ijiami.job.entity.armp.icp;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.annotations.ApiModel;
import lombok.Data;


/**
 * 实体类 BulletinApp
 * @author ZH
 * @version 1.0
 */
@ApiModel(value = "IcpWebFind", description = "企业名称通过网站查询实体类")
@TableName(value = "zy_sds_icp_web_find")
@Data
public class IcpWebFind implements Serializable{

	private static final long serialVersionUID = 1L;

	@TableId(value = "id",type = IdType.AUTO)
	private Long id;


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}


}
