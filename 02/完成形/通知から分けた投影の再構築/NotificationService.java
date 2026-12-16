package org.example.cqrsesbooksamples.chapter02._76;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

// ▶ 歓迎通知の宛先をメモリに記録し、テストから送信依頼の有無を確認できるようにする
// ▶ @Component：Spring がテストで使う通知の記録先を管理する
@Component
public class NotificationService {
    private final List<String> sentEmails = new ArrayList<>();

    public void sendWelcomeEmail(String email) {
        sentEmails.add(email);
    }

    // ▶ テストが通知依頼の履歴を読み出す。返した一覧から内部の記録は変えられない
    public List<String> sentEmails() {
        return List.copyOf(sentEmails);
    }
}
