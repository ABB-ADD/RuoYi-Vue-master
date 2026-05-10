package com.ruoyi.web.controller.SupplierRegister;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.http.MediaType;


import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 供应商接口 代理层（封一层）
 */
@RestController
@RequestMapping("/supplierRegister")
public class SupplierRegisterController {


    // 真实第三方域名
    private static final String THIRD_URL = "https://wl.lianxinsteel.com";



    private final RestTemplate restTemplate = new RestTemplate();


    // ===================== 1. 供应商注册提交 =====================
    @PostMapping("/submit")
    public Object submit(@RequestBody Map<String, Object> params) {
        String url = THIRD_URL + "/supplierRegister/submit";
        return restTemplate.postForObject(url, params, Object.class);
    }

    // ===================== 2. 文件上传 =====================
    @PostMapping("/updateFile") // 关键修复
    public Object uploadFile(@RequestParam("file") MultipartFile file,@RequestHeader(value = "Cookie", required = false) String cookie,
                             @RequestHeader(value = "Authorization", required = false) String auth) {

        String url = THIRD_URL + "/supplierRegister/updateFile";

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", file.getResource());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        // 关键：把前端的认证Cookie/Token带给第三方接口！
        if (cookie != null) headers.set("Cookie", cookie);
        if (auth != null) headers.set("Authorization", auth);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

        return response.getBody();
    }

    // ===================== 3. 获取产品属性 =====================
    @GetMapping("/queryProductAttr")
    public Object getProductAttr() {
        String url = THIRD_URL + "/supplierRegister/queryProductAttr";
        return restTemplate.getForObject(url, Object.class);
    }

    // ===================== 4. 获取产品类型 =====================
    @GetMapping("/queryProductDetailByType")
    public Object getProductType(@RequestParam("type") String type) {
        String url = THIRD_URL + "/supplierRegister/queryProductDetailByType?type=" + type;
        return restTemplate.getForObject(url, Object.class);
    }

    // ===================== 5. 获取产品类别 =====================
    @GetMapping("/queryProductDetailByNo")
    public Object getProductCategory(@RequestParam("no") String no) {
        String url = THIRD_URL + "/supplierRegister/queryProductDetailByNo?no=" + no;
        return restTemplate.getForObject(url, Object.class);
    }
}