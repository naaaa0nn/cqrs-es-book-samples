package org.example.cqrsesbooksamples.chapter02._2;

// ▶ 登録の HTTP 本文を受け取り、コントローラがコマンドを組み立てる材料にする
public record CreateUserRequest(
    String name,
    String email
) {}
