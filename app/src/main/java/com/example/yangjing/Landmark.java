package com.example.yangjing;
import static com.example.yangjing.AuthService.getAuth;
import org.json.JSONObject;
import android.util.Log;

import java.net.URLEncoder;

/**
 * 地标识别
 */
public class Landmark {

    /**
     * 重要提示代码中所需工具类
     * FileUtil,Base64Util,HttpUtil,GsonUtils请从
     * https://ai.baidu.com/file/658A35ABAB2D404FBF903F64D47C1F72
     * https://ai.baidu.com/file/C8D81F3301E24D2892968F09AE1AD6E2
     * https://ai.baidu.com/file/544D677F5D4E4F17B4122FBD60DB82B3
     * https://ai.baidu.com/file/470B3ACCA3FE43788B5A963BF0B625F3
     * 下载
     */
    public static String landmark(String path) {
        // 请求url
        String url = "https://aip.baidubce.com/rest/2.0/image-classify/v1/landmark";
        String accessToken = null;
        try {
            // 本地文件路径
            String filePath = path;
            byte[] imgData = FileUtil.readFileByBytes(filePath);
            String imgStr = Base64Util.encode(imgData);
            String imgParam = URLEncoder.encode(imgStr, "UTF-8");

            String param = "image=" + imgParam;

            // 注意这里仅为了简化编码每一次请求都去获取access_token，线上环境access_token有过期时间， 客户端可自行缓存，过期后重新获取。
            accessToken = getAuth();
            Log.d("", accessToken+"a");
            String result = HttpUtil.post(url, accessToken, param);
            System.out.println(result);
            JSONObject jsonObject = new JSONObject(result);
            String landmark = jsonObject.getJSONObject("result").getString("landmark");
            return landmark;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return accessToken;
    }


}
