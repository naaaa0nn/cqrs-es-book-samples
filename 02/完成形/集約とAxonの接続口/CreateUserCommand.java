package org.example.cqrsesbooksamples.chapter02._19;

// ▶ 名前とメールを渡し、アダプターに新規ユーザの作成を依頼する
public record CreateUserCommand(
    String name,
    String email
) {}
