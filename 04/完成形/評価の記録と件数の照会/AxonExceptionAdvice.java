// 紙面照合: 4.11
package org.example.cqrsesbooksamples.chapter04._01;

import java.util.HashMap;
import java.util.Map;

import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;


// ▶ コマンドの宛先集約が見つからない場合を、HTTP のエラー応答に変える
// ▶ @RestControllerAdvice：Spring MVC に共通例外処理として登録し、集約が見つからない原因を応答本文に載せる
@RestControllerAdvice
public class AxonExceptionAdvice {
    // ▶ @ExceptionHandler：Spring MVC が AggregateNotFoundException を受けると、このメソッドを呼ぶ
    @ExceptionHandler(AggregateNotFoundException.class)
    // ▶ @ResponseStatus：この例外応答の HTTP ステータスを 404 にする
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handle(AggregateNotFoundException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", "Not Found");
        response.put("message", ex.getMessage());

        return response;
    }
}
