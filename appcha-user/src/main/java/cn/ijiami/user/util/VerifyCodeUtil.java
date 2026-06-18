package cn.ijiami.user.util;

import cn.hutool.core.util.IdUtil;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;


/**
 * 
 * @author Administrator
 *
 */
public class VerifyCodeUtil {

	public static final String _VALID_CODE = "_validCode";

	public static final String DATETIME_FORMAT = "yyyyMMddHHmmss";

	/**
	 * 生成验证码一组字符串
	 */
	public static final String NUM_CODE = "0123456789";

	/**
	 * 验证码的个数
	 */
	public static final Integer NUM = 4;

	/**
	 * 生成验证码一组字符串
	 */
	public static final String CODE = "123456789adcdefghijkmnpqrstuvwxyZADCDEFGHIJKLMNPQRSTUVWXYZ";

	/**
	 * 验证码图片宽度
	 */
	private static final Integer WIDTH = 100;

	/**
	 * 验证吗图片高度
	 */
	private static final Integer HEIGHT = 30;

	/**
	 * 随机数
	 */
	private static final Random ran = new Random();

	private VerifyCodeUtil() {
	}

	public static String generateKey() {
		return IdUtil.simpleUUID();
	}

	/**
	 * 随机生成验证码(默认4位)
	 * 
	 * @param
	 * @return String
	 */
	public static String gen(String scopeCode, int len) {
		String nowScopCode = scopeCode;
		if (StringUtils.isEmpty(nowScopCode)) {
			nowScopCode = CODE;
		}
		int nowLen = len;
		if (nowLen <= 0) {
			nowLen = NUM;
		}
		StringBuilder stringBuilder = new StringBuilder();
		for (int i = 0; i < nowLen; i++) {
			stringBuilder.append(nowScopCode.charAt(ran.nextInt(nowScopCode.length())));
		}
		return stringBuilder.toString();
	}

	/**
	 * 随机生成验证码(默认4位)
	 * 
	 * @param
	 * @return String
	 */
	public static String generate() {
		StringBuilder stringBuilder = new StringBuilder();
		for (int i = 0; i < NUM; i++) {
			stringBuilder.append(CODE.charAt(ran.nextInt(CODE.length())));
		}
		return stringBuilder.toString();
	}

	/**
	 * 生成验证码图片
	 * 
	 * @return image
	 */
	public static BufferedImage generateImage() {
		String code = generate();
		return generateImage(code);
	}


	/**
	 * 生成验证码图片Base64字符串
	 * @param code(生成好的验证码字符串)
	 * @param w(宽度)
	 * @param h(高度)
	 * @return BufferedImage
	 */
	public static String getBase64FromImage(String code, Integer w, Integer h) throws IOException {
		BufferedImage img = generateImage(code, w, h);
		byte[] pngByte = bufferedImageToByteArray(img);
		String base64 = Base64.getEncoder().encodeToString(pngByte);
		return  "data:image/png;base64,"+base64;
	}

	/**
	 * 将BufferedImage转换为byte[]
	 * @param image
	 * @return
	 */
	private static byte[] bufferedImageToByteArray(BufferedImage image) throws IOException {
		ByteArrayOutputStream os = new ByteArrayOutputStream();
		ImageIO.write(image, "png", os);
		return os.toByteArray();
	}

	/**
	 * 生成验证码图片
	 *
	 * @param code(生成好的验证码字符串)
	 * @return image
	 */
	public static BufferedImage generateImage(String code) {
		return generateImage(code, 0, 0);
	}

	/**
	 * 生成验证码图片
	 * 
	 * @param code(生成好的验证码字符串)
	 * @param w(宽度)
	 * @param h(高度)
	 * @return BufferedImage
	 */
	public static BufferedImage generateImage(String code, Integer w, Integer h) {
		Integer newWidth;
		Integer newHeight;
		if (w == null) {
			newWidth = WIDTH;
		}else{
			newWidth = w;
		}
		if (h == null) {
			newHeight = HEIGHT;
		}else{
			newHeight = h;
		}
		// 创建BufferedImage对象
		BufferedImage img = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
		// 创建画笔
		Graphics2D graphic = img.createGraphics();
		// 设置颜色
		graphic.setColor(new Color(231, 231, 231));
		// 是用预定的颜色填充一个矩形，得到一个着色的矩形块。
		graphic.fillRect(0, 0, newWidth, newHeight);
		graphic.setColor(new Color(242, 243, 248));
		// 画正方形
		graphic.drawRect(0, 0, newWidth - 1, newHeight - 1);
		// 设置字体 风格 风格 高度
		Font font = new Font("微软雅黑", Font.ITALIC, (int) (newHeight * 0.8));
		graphic.setFont(font);
		for (int i = 0; i < NUM; i++) {
			graphic.setColor(new Color(42, 118, 251));
			// 画出验证码
			graphic.drawString(String.valueOf(code.charAt(i)), i * ((newWidth-10) / NUM) + 2, (int) (newHeight * 0.8));
		}
		for (int i = 0; i < 2; i++) {
			// 随机设置字体RGB颜色
			graphic.setColor(new Color(190, 193, 197));
			// 随机生成干扰线
			graphic.drawLine(0, ran.nextInt(newHeight), newWidth, ran.nextInt(newHeight));
		}
		return img;
	}
}
