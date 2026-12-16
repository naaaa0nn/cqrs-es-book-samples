package org.example.cqrsesbooksamples.chapter02._2;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// ▶ 照会用の行を見つけられなかったことを HTTP の呼び出し元へ伝える
// ▶ @ResponseStatus：Spring MVC がこの例外を HTTP 404 に変える
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {
}
