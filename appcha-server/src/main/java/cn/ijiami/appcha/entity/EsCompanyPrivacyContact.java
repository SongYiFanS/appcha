package cn.ijiami.appcha.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @ClassName EsCompanyPrivacyConcat
 * @Deacription 企业隐私政策联系方式
 * @Author ZH
 * @Date 2023/1/8 16:27
 * @Version 1.0
 **/
public class EsCompanyPrivacyContact {

    /**
     * 隐私政策地址
     */
    @JsonProperty("secret_url")
    @Field("secret_url")
    private String secretUrl;
    
    /**
     * 
     */
    @JsonProperty("address")
    @Field("address")
    private String address;
    
    /**
     * 手机号
     */
    @JsonProperty("phone_num")
    @Field("phone_num")
    private String phoneNum;
    
    /**
     * 邮箱
     */
    @JsonProperty("mailbox")
    @Field("mailbox")
    private String mailbox;

	public String getSecretUrl() {
		return secretUrl;
	}

	public void setSecretUrl(String secretUrl) {
		this.secretUrl = secretUrl;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPhoneNum() {
		return phoneNum;
	}

	public void setPhoneNum(String phoneNum) {
		this.phoneNum = phoneNum;
	}

	public String getMailbox() {
		return mailbox;
	}

	public void setMailbox(String mailbox) {
		this.mailbox = mailbox;
	}

}
