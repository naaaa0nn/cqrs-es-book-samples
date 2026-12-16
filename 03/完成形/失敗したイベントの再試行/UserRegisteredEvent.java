package org.example.cqrsesbooksamples.chapter03._68;

// ▶ 再試行で同じ入力を処理し直せるか確かめるためのユーザ登録の事実
public record UserRegisteredEvent(String userId, String name) {}
