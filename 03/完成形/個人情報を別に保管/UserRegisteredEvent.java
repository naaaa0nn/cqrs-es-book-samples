// 検証補助: 3.37
package org.example.cqrsesbooksamples.chapter03._33;


// ▶ ユーザ登録の事実。投影が表示名と別保管先へのつながりを作る材料
// イベントには個人情報の参照IDのみを含める
public record UserRegisteredEvent(
    String userId,
    String personalInfoId,
    String displayName
) {}
