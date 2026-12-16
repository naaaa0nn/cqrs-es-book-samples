package org.example.cqrsesbooksamples.chapter06._01;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// ▶ 受付前の照会で必要な口座が見つからないことを HTTP 側に伝える
// ▶ @ResponseStatus：この例外を Spring MVC が HTTP 404 に対応付ける
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
