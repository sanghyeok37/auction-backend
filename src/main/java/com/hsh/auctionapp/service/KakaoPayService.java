package com.hsh.auctionapp.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.hsh.auctionapp.configuration.KakaoPayProperties;
import com.hsh.auctionapp.vo.kakaopay.*;

@Service
public class KakaoPayService {

    @Autowired
    private RestTemplate kakaoPayRestTemplate;

    @Autowired
    private KakaoPayProperties kakaoPayProperties;

    private static final String BASE_URL = "https://open-api.kakaopay.com";

    // 결제 준비
    public KakaoPayReadyResponseVO ready(KakaoPayReadyRequestVO requestVO) {

        Map<String, String> body = new HashMap<>();
        body.put("cid", kakaoPayProperties.getCid());
        body.put("partner_order_id", requestVO.getPartnerOrderId());
        body.put("partner_user_id", requestVO.getPartnerUserId());
        body.put("item_name", requestVO.getItemName());
        body.put("quantity", "1");
        body.put("total_amount", String.valueOf(requestVO.getTotalAmount()));
        body.put("tax_free_amount", "0");

        String currentPath = ServletUriComponentsBuilder.fromCurrentRequest().toUriString();
        body.put("approval_url", currentPath + "/success/" + requestVO.getPartnerOrderId());
        body.put("cancel_url", currentPath + "/cancel/" + requestVO.getPartnerOrderId());
        body.put("fail_url", currentPath + "/fail/" + requestVO.getPartnerOrderId());

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body);

        ResponseEntity<KakaoPayReadyResponseVO> response =
                kakaoPayRestTemplate.exchange(
                        BASE_URL + "/online/v1/payment/ready",
                        HttpMethod.POST,
                        entity,
                        KakaoPayReadyResponseVO.class
                );

        return response.getBody();
    }

    // 결제 승인
    public KakaoPayApproveResponseVO approve(KakaoPayApproveRequestVO requestVO) {

        Map<String, String> body = new HashMap<>();
        body.put("cid", kakaoPayProperties.getCid());
        body.put("partner_order_id", requestVO.getPartnerOrderId());
        body.put("partner_user_id", requestVO.getPartnerUserId());
        body.put("tid", requestVO.getTid());
        body.put("pg_token", requestVO.getPgToken());

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body);

        return kakaoPayRestTemplate.exchange(
                BASE_URL + "/online/v1/payment/approve",
                HttpMethod.POST,
                entity,
                KakaoPayApproveResponseVO.class
        ).getBody();
    }

    // 결제 조회
    public KakaoPayOrderResponseVO order(KakaoPayOrderRequestVO requestVO) {

        Map<String, String> body = new HashMap<>();
        body.put("cid", kakaoPayProperties.getCid());
        body.put("tid", requestVO.getTid());

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body);

        return kakaoPayRestTemplate.exchange(
                BASE_URL + "/online/v1/payment/order",
                HttpMethod.POST,
                entity,
                KakaoPayOrderResponseVO.class
        ).getBody();
    }

    // 결제 취소
    public KakaoPayCancelResponseVO cancel(KakaoPayCancelRequestVO requestVO) {

        Map<String, String> body = new HashMap<>();
        body.put("cid", kakaoPayProperties.getCid());
        body.put("tid", requestVO.getTid());
        body.put("cancel_amount", String.valueOf(requestVO.getCancelAmount()));
        body.put("cancel_tax_free_amount", "0");

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body);

        return kakaoPayRestTemplate.exchange(
                BASE_URL + "/online/v1/payment/cancel",
                HttpMethod.POST,
                entity,
                KakaoPayCancelResponseVO.class
        ).getBody();
    }
}
