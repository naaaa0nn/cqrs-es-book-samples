// 紙面照合: 3.26
package org.example.cqrsesbooksamples.chapter03._21.v1;


// ▶ 既存の登録履歴が持つ項目構成。変換器は password を含む形式を読み取る
// Version 1.0
public record UserRegisteredEvent(
    String userId,
    String email,
    String password
) {}
