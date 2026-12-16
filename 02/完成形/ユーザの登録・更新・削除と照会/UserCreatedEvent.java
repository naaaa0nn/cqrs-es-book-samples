// 紙面照合: 2.9
package org.example.cqrsesbooksamples.chapter02._2;


// ▶ 登録が成立した事実。集約は ID を得て、投影は照会用の行を作る
public record UserCreatedEvent(
    String userId,  // 生成されたユーザID
    String name,    // ユーザ名
    String email    // メールアドレス
) implements UserEvent {
}
