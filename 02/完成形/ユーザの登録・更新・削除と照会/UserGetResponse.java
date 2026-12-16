package org.example.cqrsesbooksamples.chapter02._2;

// ▶ HTTP の照会成功時に返す値。公開する項目を ID と名前に絞る
public record UserGetResponse(
    String userId,
    String name
) {}
