package org.example.cqrsesbooksamples.chapter07.support;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// ▶ 照会や受付で指定された対象が見つからないことを伝える例外
// ▶ @ResponseStatus：Spring MVC がこの例外を HTTP 404 として返す
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
