    package com.iotplatform.device.application.service;

    import cn.hutool.core.codec.Base64;
    import org.bouncycastle.jce.provider.BouncyCastleProvider;

    import java.io.ByteArrayOutputStream;
    import java.io.IOException;
    import java.io.OutputStreamWriter;
    import java.nio.charset.StandardCharsets;
    import java.security.*;
    import java.security.spec.ECGenParameterSpec;
    import java.security.spec.PKCS8EncodedKeySpec;
    import java.security.spec.X509EncodedKeySpec;
    import java.util.HashMap;
    import java.util.Map;

    /**
     * 文件名: AuthKeyUtils.java
     * <p>
     * 功能描述: authKey工具类
     * <p>
     * 创建时间: 2025/4/1 09:37
     *
     * @author zhongdengjia
     * @version 1.0
     * @since 1.0.0
     */
    public class AuthKeyUtils {

        /**
         * 生成密钥对并返回Map，其中key是公钥字符串，value是私钥字符串
         *
         * @return Map<String, String> 公钥字符串到私钥字符串的映射
         */
        public static Map<String, String> generateKeyPairMap() {
            // EC 非对称加密
            Security.addProvider(new BouncyCastleProvider());
            KeyPairGenerator generator;
            try {
                generator = KeyPairGenerator.getInstance("EC", "BC");
                generator.initialize(new ECGenParameterSpec("secp256r1"));
            } catch (Exception e) {
                throw new IllegalArgumentException("生成密钥对失败", e);
            }

            KeyPair keyPair = generator.generateKeyPair();

            // 将公钥和私钥都转换为Base64字符串
            String publicKeyString = Base64.encode(keyPair.getPublic().getEncoded());
            String privateKeyString =Base64.encode(keyPair.getPrivate().getEncoded());

            // 创建并返回Map
            Map<String, String> keyPairMap = new HashMap<>();
            keyPairMap.put(publicKeyString, privateKeyString);

            return keyPairMap;
        }

        //转化为PrivateKey
        public static PrivateKey strToPrivateKey(String authPrivateKey) throws Exception {
            //转换byte[]
            byte[] privateKeyBytes = Base64.decode(authPrivateKey);
            // 创建PKCS8EncodedKeySpec对象
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            // 获取KeyFactory对象
            KeyFactory keyFactory = KeyFactory.getInstance("EC"); // 指定密钥算法为EC
            // 转换为privateKey
            return keyFactory.generatePrivate(keySpec);
        }

        //转化为PublicKey
        public static PublicKey strToPublicKey(String publicKeyString) throws Exception {
            // 解码 Base64 编码的公钥字符串
            byte[] encoded = Base64.decode(publicKeyString);
            // 创建 X509EncodedKeySpec 对象
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(encoded);
            // 获取 KeyFactory 对象（指定算法为 EC）
            KeyFactory keyFactory = KeyFactory.getInstance("EC");
            // 生成 PublicKey 对象
            return keyFactory.generatePublic(keySpec);
        }

        //转化为PEM PrivateKey
        public static String toPemFormatPrivateKey(String base64PrivateKey) throws IOException {
            // 创建一个ByteArrayOutputStream来存储PEM格式的私钥
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            try (OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8)) {
                // 写入PEM格式的头部
                writer.write("-----BEGIN PRIVATE KEY-----\n");

                // 将Base64字符串分行为每行64个字符
                for (int i = 0; i < base64PrivateKey.length(); i += 64) {
                    int end = Math.min(i + 64, base64PrivateKey.length());
                    writer.write(base64PrivateKey.substring(i, end));
                    writer.write("\n");
                }

                // 写入PEM格式的尾部
                writer.write("-----END PRIVATE KEY-----\n");
            }

            // 返回PEM格式的私钥字符串
            return outputStream.toString(String.valueOf(StandardCharsets.UTF_8));
        }

        //转化为PEM PublicKey
        public static String toPemFormatPublicKey(String base64PublicKey) throws IOException {
            // 创建一个ByteArrayOutputStream来存储PEM格式的私钥
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            try (OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8)) {
                // 写入PEM格式的头部
                writer.write("-----BEGIN PUBLIC KEY-----\n");

                // 将Base64字符串分行为每行64个字符
                for (int i = 0; i < base64PublicKey.length(); i += 64) {
                    int end = Math.min(i + 64, base64PublicKey.length());
                    writer.write(base64PublicKey.substring(i, end));
                    writer.write("\n");
                }

                // 写入PEM格式的尾部
                writer.write("-----END PUBLIC KEY-----\n");
            }

            // 返回PEM格式的私钥字符串
            return outputStream.toString(String.valueOf(StandardCharsets.UTF_8));
        }
        /**
         * 使用私钥签名
         */
        public static String sign(String data, String privateKeyBase64) throws Exception {
            PrivateKey privateKey = strToPrivateKey(privateKeyBase64);
            Signature signature = Signature.getInstance("SHA256withECDSA", "BC");
            signature.initSign(privateKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            return Base64.encode(signature.sign());
        }
        /**
         * 使用公钥验证签名
         */
        public static boolean verify(String data, String signatureBase64, String publicKeyBase64) throws Exception {
            PublicKey publicKey = strToPublicKey(publicKeyBase64);
            Signature signature = Signature.getInstance("SHA256withECDSA", "BC");
            signature.initVerify(publicKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.decode(signatureBase64));
        }
        /**
         * 参考
         * @param args
         */
        public static void main(String[] args) throws Exception {
            Map<String, String> keyPairMap = generateKeyPairMap();
            System.out.println("keyPairMap = " + keyPairMap);

            // 获取公钥
            String publicKeyString = keyPairMap.keySet().iterator().next();
            System.out.println("publicKeyString = " + publicKeyString);

            // 私钥
            String privateKeyString = keyPairMap.get(publicKeyString);
            System.out.println("privateKeyString = " + privateKeyString);

            // 1. 生成时间戳
            String timestamp = String.valueOf(System.currentTimeMillis());

            // 2. 构建待签名数据
            String dataToSign = "deviceId" + timestamp;

            // 3. 使用私钥签名
            String signature = AuthKeyUtils.sign(dataToSign, privateKeyString);
            System.out.println("✓ 注册请求签名生成成功");
            //校验
            boolean verify = verify(dataToSign, signature, publicKeyString);
            System.out.println(verify);
        }




    }
