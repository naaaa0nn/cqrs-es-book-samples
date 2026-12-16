package org.example.cqrsesbooksamples.chapter03._33;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// ▶ 参照 ID で訂正対象の個人情報を見つけられないことを表す
// ▶ @ResponseStatus：Spring MVC がこの例外を HTTP 404 に変え、個人情報の行が見つからないことを伝える
@ResponseStatus(HttpStatus.NOT_FOUND)
public class PersonalInfoNotFoundException extends RuntimeException {
    public PersonalInfoNotFoundException(String personalInfoId) {
        super("Personal information not found: " + personalInfoId);
    }
}
