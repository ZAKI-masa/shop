package jp.co.xyz.shop.interceptor;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpSession;

@Aspect
@Component
public class AccessInfoInterceptor {
    @Autowired
    private HttpSession session;

    @Before("execution(* jp.co.xyz.shop.controller.*.*(..)) && "
            + "@annotation(org.springframework.web.bind.annotation.GetMapping)")
    public void printLog(JoinPoint joinPoint) {
        // セッションからスコープ変数「userId」の値を取得
        Integer userId = (Integer) session.getAttribute("userId");

        // 実行対象のクラス名を取得
        String className = joinPoint.getTarget().getClass().toString();

        // 実行対象のメソッド名を取得
        String methodName = joinPoint.getSignature().getName();

        // ログ出力を行う情報（ロガー）を生成
        Log log = LogFactory.getLog(AccessInfoInterceptor.class);

        // ログを出力
        log.info("ユーザID:" + userId + "/クラス名:" + className + "/メソッド名:" + methodName);
    }
}