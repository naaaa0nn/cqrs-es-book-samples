package org.example.cqrsesbooksamples.chapter03._33;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// ▶ 参照 ID を窓口にし、個人情報をユーザの履歴とは別の表で管理する
// ▶ @Repository：Spring が個人情報を JDBC で保存・取得する部品を管理する
@Repository
public class PersonalInformationStore {
    private final JdbcTemplate jdbcTemplate;
    private final EncryptionService encryptionService;

    public PersonalInformationStore(JdbcTemplate jdbcTemplate,
                                   EncryptionService encryptionService) {
        this.jdbcTemplate = jdbcTemplate;
        this.encryptionService = encryptionService;
    }

    // ▶ 登録時に暗号化して保存し、集約の履歴に載せる参照 ID を返す
    public String store(PersonalInformation info) {
        var id = UUID.randomUUID().toString();
        var encrypted = encryptionService.encrypt(info);

        jdbcTemplate.update(
            "INSERT INTO personal_information (id, email, phone_number, address, created_at) VALUES (?, ?, ?, ?, ?)",
            id,
            encrypted.email(),
            encrypted.phoneNumber(),
            encrypted.address(),
            Instant.now()
        );

        return id;
    }

    // ▶ 詳細表示や訂正に使う。行がある場合だけ保存した内容を復号する
    public Optional<PersonalInformation> retrieve(String id) {
        var result = jdbcTemplate.query(
            "SELECT email, phone_number, address FROM personal_information WHERE id = ?",
            (rs, rowNum) -> new EncryptedPersonalInformation(
                rs.getString("email"),
                rs.getString("phone_number"),
                rs.getString("address")
            ),
            id
        );

        return result.isEmpty()
            ? Optional.empty()
            : Optional.of(encryptionService.decrypt(result.get(0)));
    }

    public void delete(String id) {
        // 参照IDパターンの狙いどおり、外部ストア側は本当に消す（物理削除）
        jdbcTemplate.update(
            "DELETE FROM personal_information WHERE id = ?",
            id
        );
    }

    // ▶ 訂正後の個人情報で行を置き換え、呼び出し元が持つ参照 ID は保つ
    public void update(String id, PersonalInformation info) {
        var encrypted = encryptionService.encrypt(info);

        jdbcTemplate.update(
            "UPDATE personal_information SET email = ?, phone_number = ?, address = ?, updated_at = ? WHERE id = ?",
            encrypted.email(),
            encrypted.phoneNumber(),
            encrypted.address(),
            Instant.now(),
            id
        );
    }
}
