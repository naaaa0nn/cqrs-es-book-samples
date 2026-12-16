// 紙面照合: 2.5
package org.example.cqrsesbooksamples.chapter02._2;


// ▶ HTTP の登録入力から作り、名前とメールを新規集約の作成に渡す
public record CreateUserCommand(
    String name,  // ユーザ名
    String email  // メールアドレス
) {}
