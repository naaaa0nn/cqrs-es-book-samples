package org.example.cqrsesbooksamples.chapter03._35;

// ▶ 暗号化した個人情報を、登録の履歴に載せる側へ渡す値
public record EncryptionResult(
    String encryptedData
) {}
