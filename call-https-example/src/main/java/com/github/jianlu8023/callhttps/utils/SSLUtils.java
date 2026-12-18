package com.github.jianlu8023.callhttps.utils;

import javax.net.ssl.*;
import java.security.*;
import java.security.cert.*;

/**
 * 仅用于本地演示：信任所有证书 + 关闭主机名校验。
 * 生产环境严禁使用本类，应使用正规 CA 证书并保留默认校验。
 */
public class SSLUtils {

    /**
     * 创建信任所有证书的 SSLContext（仅限演示）。
     * 注意：使用 TLS 而非过时的 SSL 协议；不校验证书链与主机名。
     */
    public static SSLContext createSSLContext() {
        try {
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] x509Certificates, String s) {
                }
                @Override
                public void checkServerTrusted(X509Certificate[] x509Certificates, String s) {
                }
                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            }}, new SecureRandom());
            return sslContext;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 信任所有证书的 TrustManager（仅限演示，配合 createSSLContext 使用）。
     */
    public static TrustManager[] getTrustAllCerts() {
        return new TrustManager[]{new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] x509Certificates, String s) {
            }
            @Override
            public void checkServerTrusted(X509Certificate[] x509Certificates, String s) {
            }
            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[]{};
            }
        }};
    }


}
