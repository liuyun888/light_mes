package cn.c2p.mes.module.backend.controller.app.member;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

import java.net.URI;

/**
 * 人脸认证代理页面：用于微信小程序 web-view 加载爱签 H5。
 * <p>
 * 微信小程序 web-view 的「业务域名」需配置自有域名（如 test.qmdzsw.cn），无法直接配置第三方爱签域名。
 * 通过本代理，web-view 加载自有域名页面，页面内用 iframe 嵌入爱签人脸识别，从而规避业务域名限制。
 */
@Hidden
@RestController
@RequestMapping("/member")
public class AppFaceAuthProxyController {

    private static final String[] ALLOWED_HOSTS = {"prev.asign.cn", "oapi.asign.cn", "asign.cn"};

    @GetMapping(value = "/face-auth-proxy", produces = MediaType.TEXT_HTML_VALUE)
    public String faceAuthProxy(@RequestParam("url") String url) {
        String targetUrl = url.trim();
        if (targetUrl.isEmpty()) {
            return errorHtml("缺少 url 参数");
        }
        if (!isAllowedUrl(targetUrl)) {
            return errorHtml("非法 URL");
        }
        String escaped = HtmlUtils.htmlEscape(targetUrl);
        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no\"></head>"
                + "<body style=\"margin:0;padding:0;overflow:hidden\">"
                + "<iframe src=\"" + escaped + "\" allow=\"camera *; autoplay *;\" "
                + "style=\"position:fixed;top:0;left:0;width:100%;height:100%;border:none\" "
                + "allowfullscreen></iframe></body></html>";
    }

    private boolean isAllowedUrl(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            if (host == null) return false;
            host = host.toLowerCase();
            for (String allowed : ALLOWED_HOSTS) {
                if (host.equals(allowed) || host.endsWith("." + allowed)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private String errorHtml(String msg) {
        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\"></head><body style=\"padding:20px;font-size:14px;color:#f56c6c\">" + HtmlUtils.htmlEscape(msg) + "</body></html>";
    }
}
