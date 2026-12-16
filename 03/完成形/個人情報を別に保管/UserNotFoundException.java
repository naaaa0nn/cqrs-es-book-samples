package org.example.cqrsesbooksamples.chapter03._33;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// ▶ 操作に必要なユーザの照会行が見つからず、処理を続けられないことを表す
// ▶ @ResponseStatus：Spring MVC がこの例外を HTTP 404 に変え、ユーザが見つからないことを伝える
@ResponseStatus(HttpStatus.NOT_FOUND)
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String userId) {
        super("User not found: " + userId);
    }
}
