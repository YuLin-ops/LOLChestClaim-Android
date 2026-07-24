package com.lolchest.android.service;

import android.util.Log;

import com.lolchest.android.model.GiftArea;
import com.lolchest.android.model.GiftClaimResult;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class GiftClaimService {

    private static final String TAG = "GiftClaimService";

    public static final List<GiftArea> GIFT_AREAS = new ArrayList<GiftArea>() {{
        add(new GiftArea("1", "艾欧尼亚"));
        add(new GiftArea("2", "比尔吉沃特"));
        add(new GiftArea("3", "祖安"));
        add(new GiftArea("4", "诺克萨斯"));
        add(new GiftArea("5", "班德尔城"));
        add(new GiftArea("6", "德玛西亚"));
        add(new GiftArea("7", "皮尔特沃夫"));
        add(new GiftArea("8", "战争学院"));
        add(new GiftArea("9", "弗雷尔卓德"));
        add(new GiftArea("10", "巨神峰"));
        add(new GiftArea("11", "雷瑟守备"));
        add(new GiftArea("12", "无畏先锋"));
        add(new GiftArea("13", "裁决之地"));
        add(new GiftArea("14", "黑色玫瑰"));
        add(new GiftArea("15", "暗影岛"));
        add(new GiftArea("16", "恕瑞玛"));
        add(new GiftArea("17", "钢铁烈阳"));
        add(new GiftArea("18", "水晶之痕"));
        add(new GiftArea("19", "均衡教派"));
        add(new GiftArea("20", "扭曲丛林"));
        add(new GiftArea("21", "教育网专区"));
        add(new GiftArea("22", "影流"));
        add(new GiftArea("23", "守望之海"));
        add(new GiftArea("24", "征服之海"));
        add(new GiftArea("25", "卡拉曼达"));
        add(new GiftArea("26", "巨龙之巢"));
        add(new GiftArea("27", "皮城警备"));
        add(new GiftArea("30", "男爵领域"));
    }};

    private static final String GIFT_URL_TEMPLATE = "https://apps.game.qq.com/daoju/igw/main?_service=buy.plug.svr.sysc_ext&paytype=8&iActionId=22565&propid=338943&buyNum=1&_app_id=1006&_plug_id=72007&_biz_code=lol&areaid=%s&roleid=%s&source={\"p\":\"recommend\",\"pp\":\"list\",\"w\":\"\",\"adidx\":0,\"ridx\":0}&appext={\"sfileMD5\":\"21bf8aac30198d18c7e6b1399f8df141\"}&reportUserUin=%s";

    private static final String LOL_CLIENT_UA = "Mozilla/5.0 (Windows NT 6.2; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) LeagueOfLegendsClient/16.14.794.5912 (CEF 108) Safari/537.36";

    private final OkHttpClient client;
    private final String cookieHeader;

    public GiftClaimService(String cookieHeader) {
        this.client = new OkHttpClient();
        this.cookieHeader = cookieHeader;
    }

    private String stripUINPrefix(String uin) {
        if (uin != null && uin.startsWith("o")) {
            return uin.substring(1);
        }
        return uin != null ? uin : "";
    }

    private int extractEssenceAmount(String msg) {
        try {
            JSONArray array = new JSONArray(msg);
            if (array.length() > 0) {
                JSONObject item = array.getJSONObject(0);
                String sMsg = item.optString("sMsg", "");
                Pattern pattern = Pattern.compile("(\\d+)\\s*蓝色精粹");
                Matcher matcher = pattern.matcher(sMsg);
                if (matcher.find()) {
                    return Integer.parseInt(matcher.group(1));
                }
            }
        } catch (JSONException e) {
            Log.e(TAG, "Failed to parse essence amount", e);
        }
        return 0;
    }

    public interface ClaimCallback {
        void onLog(String message);
        void onProgress(int current, int total, GiftClaimResult result);
        void onComplete(int success, int limit, int error, int essence);
    }

    public void claimAllGifts(final String uin, final ClaimCallback callback) {
        final String numericUIN = stripUINPrefix(uin);
        final String roleId = numericUIN;

        new Thread(new Runnable() {
            @Override
            public void run() {
                int successCount = 0;
                int limitCount = 0;
                int errorCount = 0;
                int totalEssence = 0;
                int total = GIFT_AREAS.size();

                for (int i = 0; i < total; i++) {
                    GiftArea area = GIFT_AREAS.get(i);
                    String urlString = String.format(GIFT_URL_TEMPLATE, area.getId(), roleId, numericUIN);

                    try {
                        Request request = new Request.Builder()
                                .url(urlString)
                                .get()
                                .header("Host", "apps.game.qq.com")
                                .header("User-Agent", LOL_CLIENT_UA)
                                .header("Referer", "https://lol.qq.com/")
                                .header("Origin", "https://lol.qq.com")
                                .header("Cookie", cookieHeader)
                                .header("Accept", "application/json, text/javascript, */*; q=0.01")
                                .header("Connection", "keep-alive")
                                .build();

                        Response response = client.newCall(request).execute();

                        if (response.isSuccessful() && response.body() != null) {
                            String body = response.body().string();
                            try {
                                JSONObject json = new JSONObject(body);
                                String ret = json.optString("ret", "");
                                String msg = json.optString("msg", "");

                                if ("0".equals(ret)) {
                                    int essence = extractEssenceAmount(msg);
                                    totalEssence += essence;
                                    callback.onLog("✅ [" + area.getName() + "] 领取成功 +" + essence + " 蓝色精粹");
                                    callback.onProgress(i + 1, total, new GiftClaimResult(area, true, "领取成功", essence));
                                    successCount++;
                                } else if ("-6350".equals(ret) || msg.contains("限购")) {
                                    callback.onLog("⛔ [" + area.getName() + "] 每日限购");
                                    callback.onProgress(i + 1, total, new GiftClaimResult(area, false, "每日限购", 0));
                                    limitCount++;
                                } else {
                                    callback.onLog("❌ [" + area.getName() + "] 失败: " + msg);
                                    callback.onProgress(i + 1, total, new GiftClaimResult(area, false, msg, 0));
                                    errorCount++;
                                }
                            } catch (JSONException e) {
                                callback.onLog("❌ [" + area.getName() + "] 非JSON响应: " + body.substring(0, Math.min(100, body.length())));
                                callback.onProgress(i + 1, total, new GiftClaimResult(area, false, "非JSON响应", 0));
                                errorCount++;
                            }
                        } else {
                            callback.onLog("❌ [" + area.getName() + "] 请求失败");
                            callback.onProgress(i + 1, total, new GiftClaimResult(area, false, "请求失败", 0));
                            errorCount++;
                        }
                    } catch (IOException e) {
                        callback.onLog("❌ [" + area.getName() + "] 网络错误: " + e.getMessage());
                        callback.onProgress(i + 1, total, new GiftClaimResult(area, false, "网络错误", 0));
                        errorCount++;
                    }

                    if (i < total - 1) {
                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }

                callback.onLog("━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                callback.onLog("🏁 任务结束 | 成功: " + successCount + ", 限购: " + limitCount + ", 失败: " + errorCount);
                callback.onLog("💰 总计领取: " + totalEssence + " 蓝色精粹");
                callback.onLog("━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                callback.onComplete(successCount, limitCount, errorCount, totalEssence);
            }
        }).start();
    }
}