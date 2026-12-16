// 紙面照合: 2.9
package org.example.cqrsesbooksamples.chapter02._2;


// ▶ 変更の種類にかかわらず、どのユーザの事実かを ID でたどれるようにする
// すべてのユーザ関連イベントの共通インターフェース
public interface UserEvent {
    String userId();  // ユーザIDを取得するメソッド
}
