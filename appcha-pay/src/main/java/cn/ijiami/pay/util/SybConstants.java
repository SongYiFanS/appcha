package cn.ijiami.pay.util;

public class SybConstants {
	//正式环境测试参数
	public static final String SYB_ORGID = "";//集团/机构模式下该参数不为空，且appid与key是与次参数对应
	public static final String SYB_CUSID = "564584073997VA3";
	public static final String SYB_APPID = "00345513";
	public static final String SYB_MD5_APPKEY = "a0ea3fa20dbd7bb4d5abf1d59d63bae8";
	public static final String SYB_APIURL = "https://vsp.allinpay.com/apiweb/unitorder";//生产环境
	public static final String SIGN_TYPE = "RSA";
	public static final String SYB_RSACUSPRIKEY = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQDf3Gw5WJRhNhaw+7f6pNWRIu9WOovKpkerhaXxmgmdMramvmMemJNuMQ9Q++oObLmFF6S17I8juxowg51j4OOJ7RZNg77dkljrFKAKCyITAJASG1s4vNvymJUHCi18NAKiO6IvqslJc3OAOGO10AzwdTn7kLziFrBigWw23XjT2YwSfRxvpTn6KHuNKOuEcvQ5Opl+JJTVfd9ZeMhZvx+mYCVNCNMOjIghNF2tAOax2LkCGP2C3OTqXmK0WhZQKaJmRmMHmL30xAi9vCV4rK1uL3aTbGlfTvFScaYgqI+w/Edl0Cy923zrNXGu/aYi2yzaIRy5MvYalfiiARZXfzLZAgMBAAECggEADmMoQXdD8gt74dwLsvwtDarlHvGcUmXlbUyloaV4wLWlr4nE7Q55Szez+Ex4enzaX4dpepe9i1pXEI8k6mpltVObf1fcSHlDZbhpoLuecQI0QDWp4zegGzNbQJyS18yv7qVOgynCzgmxfqghIGpCqqGeHGDtAsragzo2LkCFp3fRDhBdhjgiwHFT/yQF4/qHhsu2d5EHNNikZv8k4llHCkXqnv6IceCy+9MaVnoSTCdcnx6AuE8QGhbG5Lq7zCoJKuEDJZHxcuUQ5zgU2pDN9CoS126Vy89qJgsklV+FfeKJYJqR8S7OqYmWjWF3Xb52eWz0MaN93iJDVMwKlU0WUQKBgQD7SKLopIeybyR9YzJKkjEBfR5eKbRW+0pDU9UMx5GGlOKa5pHPqWO/0UcIf/Gq4dd5RVw31uifSOQqD/QJtpYNb5itrUyF/us+nkapIjg5dVGb5Y0CrP1d1x5AMt9JdZjv/RFqYEtFSJuZcZLLKVFLdyNz0HP9S7xVqHjsyav4CwKBgQDkEAa3pdFgH43P8Y89/5p42ou+p9uHpTY1NNTZYicxSRsGVWBwCuTmq3RfiLBfLAtppTVd7xEtfg0AwXk5KCxrlBWjcsk9Qgg1j/YWzEPMaDYqVFHVaU+DGrsMbmM8LcWazeJXpy5+mpAdWONlHK3ZIKe95xAzyUAkXnZz3ZY7KwKBgCyiXVWHjBb0yP2AtjkquIu0JsXBEKh2oF1PMcPAWygVoB61n+bMBszWppBq8YlR7k07NcMxaEaK0wRpqwZiqUqfrPYEl1ghzLVltdVrH6ONJD7VynNUOPkHMfdjUeghfFX8lLBZhGU9HW5nDxUJNMh71A9JUqEGZ+CrOTeOJv67AoGBAJGU9WTH8dbFbbY/AexWvNnG0Iv9BPMa8HaYagL2WARrIVgyqeP74FCrRBcz3zpxmDtxHZb/49xBabWAy4xD688kcYer33A+NZVTd4joDaNvJpxwxOhRWFNdfeeak7g3k7uVD5ZafyCMM9C4DDhgTU2cPdfIpxwXrN1Ke5zM53iPAoGBAPhIlqEPViIoIoe7vEkbxqPNwVTasforXda1Oi7drfQ6Fdsi8qcs5zsiHSXg5kIOhCwNlGw506RLoIUmeo7rdO7lHU7qhigl13H85GzhAx2L3KWEkz/tBvLgYPzOdCGrSs9Xotm099w6V6yQviIplRMdEqC15vh5ASxgiPZYStle";
	public static final String SYB_RSATLPUBKEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA39xsOViUYTYWsPu3+qTVkSLvVjqLyqZHq4Wl8ZoJnTK2pr5jHpiTbjEPUPvqDmy5hRekteyPI7saMIOdY+Djie0WTYO+3ZJY6xSgCgsiEwCQEhtbOLzb8piVBwotfDQCojuiL6rJSXNzgDhjtdAM8HU5+5C84hawYoFsNt1409mMEn0cb6U5+ih7jSjrhHL0OTqZfiSU1X3fWXjIWb8fpmAlTQjTDoyIITRdrQDmsdi5Ahj9gtzk6l5itFoWUCmiZkZjB5i99MQIvbwleKytbi92k2xpX07xUnGmIKiPsPxHZdAsvdt86zVxrv2mItss2iEcuTL2GpX4ogEWV38y2QIDAQAB";
//	/**商户sm2私钥,用于向通联发起请求前进行签名**/
	public static final String SYB_SM2PPRIVATEKEY = "MIGTAgEAMBMGByqGSM49AgEGCCqBHM9VAYItBHkwdwIBAQQgjj4Rk+b0YjwO+UwXofnHf4bK+kaaY5Btkd8nMP2VimmgCgYIKoEcz1UBgi2hRANCAAQqlALW4qGC3bP1x3wo5QsKxaCMEZJ2ODTTwOQ+d8UGU7GoK/y/WMBQWf5upMnFU06p5FxGooXYYoBtldgm03hq";
//	/**通联平台sm2公钥，用于请求返回或者通联通知的验签**/
	public static final String SYB_SM2TLPUBKEY = "MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEBQicgWm0KAMqhO3bdqMUEDrKQvYg8cCXHhdGwq7CGE6oJDzJ1P/94HpuVdBf1KidmPxr7HOH+0DAnpeCcx9TcQ==";

	//564584073997VA3  564584073997V7G,这是智通的商户号，收银宝登录账号：564584073997V7G，登录密码TL124578，交易密码：ZT124578
    //{"appid":"00345453","body":"Royal Guards 小老虎女士防滑手套","cusid":"564584073997V7G","isdirectpay":"1","notify_url":"http://jts.local.haishi.net.cn:8007/admin-api/pay/notify/order/42","paytype":"W06","randomstr":"FFTjFeQC2vPr4cakhVdaqRx6QFghqOJ3","remark":"Royal Guards 小老虎女士防滑手套","sign":"pyxY4kEjqOAdhfiUDDtyRqZH7bXTtGPMlBPJ1qjbCttaVpGJ1jDe2hRERLsaTMJjZ1T9iT/3ny1cGW7KXCvSg4Hi3vvQ+E5xvGhaCYB0FsCFQX41h94rb7i7VDFliB1kSG2uSFGbRLEbk701dNK5T/a45fDGPc4bOZCRUt1q7Kirwjw761aJnT9J4WRoVn1HMtq3HIQNV25td+5t8aAbPyHbGC90Q+N/QkZKRkjMY4QcI9VMDz8G4SVUhD25XZe82lq94rSOmXXiIe7HBrPSL2liGPoZUikwRjqGR7PXL4ZdICGYdezpTJ/WONPmkgrbfBQ16olqiRw608kKKYsGLg==","signtype":"RSA","trxamt":"15800","unireqsn":"P202504181351541","validtime":"119","version":"12"}
	//接口下单走paytype=W11
	//{"appid":"00345453","body":"高尔夫锦标赛","cusid":"564584073997V7G","isdirectpay":"1","notify_url":"http://jts.local.haishi.net.cn:8007/admin-api/pay/notify/order/50","paytype":"A02","randomstr":"uKzMcsVGFFcVX3GhwiTDnrUkSriMVxen","remark":"高尔夫锦标赛","reqsn":"P202504011610061","sign":"VlrQ7lgsVlciUfRduzrtxLQqCmDdkzIbo8p9OPLCE9Ht9GvuiC6yRKXznja1dxWcXBpZItePGselYSLUDpXuUcC1GOab++/EPtA/PX9hBVV4OVMAvWN4idub+dH45xzK2L7/t84zU/gfrPCOkqv8TrAN3jP6ND5bUjl9h+/h1BJqHLlMIKg+6sJaSSRtl1VJn62NW2kWHSGAFg3f/ip0MI0d4jVkzCdNvpFECfYc9LYGzJhfiHFxIzQ+a2eYk/93XNu3EMO4tvpWRBkavxszmxoJ3djlrFk64HxsmBJT7zC9zdUI0b7EAMp2+0/HaboLi6F34a5lSBA+VhIeD7MTgA==","signtype":"RSA","trxamt":"100","validtime":"29","version":"12"}
	//测试环境调试参数
//	public static final String SYB_ORGID = "";
//	public static final String SYB_CUSID = "990581007426001";
//	public static final String SYB_APPID = "00000051";
//	public static final String SYB_MD5_APPKEY = "allinpay888";
//	public static final String SYB_APIURL = "https://test.allinpaygd.com/apiweb/unitorder";//生产环境
//	public static final String SIGN_TYPE = "MD5";
	/**商户RSA私钥,用于向通联发起请求前进行签名**/
//	public static final String SYB_RSACUSPRIKEY = "MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAK5aIo+E1eyWwEIgMB8ZEZRAaWjSAglmfKVhzy8N1eLjAlqPjJgOCqXGEYt/r61AyIjCCJiYVDTHzcqstmbBU7HKpYjTsquCLjRWcL/fhMwMGBSg2bP5mqw5locSOz1gtRujmd3kZo9OIJuWtfG2+wgPPdKUdGZS+5K8WtWCF4z1AgMBAAECgYAPvvqvkPzb9tpqrmsCJ/qvM6kBazP9Ytjfe8ehFYQLT1qrUJsPMXdzNMHpYhD82eSyeymZFGrIcIIMq4/2lD+pYOMQTMGGjoVb2wnQhZFqPdgjXgOQ90E43X69jD3p5F8CuKVNa13I4l3iyfzlVIL780JPdJdug7yKEFdSeOQZUQJBAONlFpIqz87pbnwzfgO5kRTbbI7DcyObb8OEeCK3VlGB3r9P4NoMEDaXm+HnIdv53gnFq+xgbREWUt2nFq9dSUUCQQDESOIdSvIBc3KQTYR+cnlQTH0SOvm0Tlx4KekBCLxTFAFyBqnOBLdVyQb6Z1wxGz855AjnNbHy1rFhUYQ6hPfxAkAIRZUcnBITJMqwGe9rk0SDzbeVOebmVLEsG5WDLcgmDuNbcjxrsiSk178D6LSCnARHtrkaUCenh3hcN8fLeUlBAkABNP2G9pYEYkRbFM7yxBtw3feK7Cfq7uxspL1VD0uxKxdTLy1OIgNKmMDdO1N6zdMWtQtE+LSObLmMgqbQgU7RAkBFX5kl4+B3k+/aCYB/ndqd1nQIr4SNAtLFJDtlW2xah9W2lQL/7KQDT4o4dUMY51m7Bu61SAmKtralv7Hf25yf";
//	/**通联平台RSA公钥，用于请求返回或者通联通知的验签**/
//	public static final String SYB_RSATLPUBKEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDYXfu4b7xgDSmEGQpQ8Sn3RzFgl5CE4gL4TbYrND4FtCYOrvbgLijkdFgIrVVWi2hUW4K0PwBsmlYhXcbR+JSmqv9zviVXZiym0lK3glJGVCN86r9EPvNTusZZPm40TOEKMVENSYaUjCxZ7JzeZDfQ4WCeQQr2xirqn6LdJjpZ5wIDAQAB";
//
//	/**商户sm2私钥,用于向通联发起请求前进行签名**/
//	public static final String SYB_SM2PPRIVATEKEY = "MIGTAgEAMBMGByqGSM49AgEGCCqBHM9VAYItBHkwdwIBAQQgjj4Rk+b0YjwO+UwXofnHf4bK+kaaY5Btkd8nMP2VimmgCgYIKoEcz1UBgi2hRANCAAQqlALW4qGC3bP1x3wo5QsKxaCMEZJ2ODTTwOQ+d8UGU7GoK/y/WMBQWf5upMnFU06p5FxGooXYYoBtldgm03hq";
//	/**通联平台sm2公钥，用于请求返回或者通联通知的验签**/
//	public static final String SYB_SM2TLPUBKEY = "MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAE/BnA8BawehBtH0ksPyayo4pmzL/u1FQ2sZcqwOp6bjVqQX4tjo930QAvHZPJ2eez8sCz/RYghcqv4LvMq+kloQ==";
	
}
