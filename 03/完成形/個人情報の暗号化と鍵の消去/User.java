// 紙面照合: 3.39
package org.example.cqrsesbooksamples.chapter03._35;


// ▶ 個人情報を暗号化して登録の事実を作り、集約状態には ID と鍵参照を持つ
public record User(String userId, String keyReference, boolean deleted) {
    // ▶ 登録の判断時に暗号化し、履歴に載せる暗号文を作る
    public static UserRegisteredEvent create(String userId, String keyReference, PersonalData personalData) {
        var encryptionResult = encryptPersonalData(keyReference, personalData);

        return new UserRegisteredEvent(
            userId,
            keyReference,
            encryptionResult.encryptedData()
        );
    }

    // ▶ 登録済みの状態を得るには識別情報だけあればよく、暗号文は復号しない
    public static User applyEvent(UserRegisteredEvent event) {
        return new User(event.userId(), event.keyReference(), false);
    }

    private static EncryptionResult encryptPersonalData(String keyReference, PersonalData personalData) {
        var plain = personalData.name() + "," + personalData.email();
        return new EncryptionResult(KeyVault.encrypt(keyReference, plain));
    }
}
