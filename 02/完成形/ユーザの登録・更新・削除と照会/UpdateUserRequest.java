package org.example.cqrsesbooksamples.chapter02._2;

// ▶ 更新の HTTP 本文で受け取る変更内容。対象 ID は URL から別に受け取る
public record UpdateUserRequest(
    String name,
    String email
) {}
