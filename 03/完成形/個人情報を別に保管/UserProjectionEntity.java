package org.example.cqrsesbooksamples.chapter03._33;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 表示名を保持し、必要なときに別保管の個人情報を探せる照会用の行
// ▶ @Entity：JPA が UserProjectionEntity を照会行として読み書きする
@Entity
// ▶ @Table：表示名と参照 ID を持つ行の JPA の保存先を users_33 表に指定する
@Table(name = "users_33")
public class UserProjectionEntity {
    // ▶ @Id：JPA の主キーを userId に指定し、表示名と参照 ID を引けるようにする
    @Id
    private String userId;
    private String personalInfoId;
    private String displayName;
    private Instant createdAt;

    // ▶ JPA が照会行を読み戻すとき、まず空のオブジェクトを作るために使う
    protected UserProjectionEntity() {}

    public UserProjectionEntity(String userId, String personalInfoId, String displayName, Instant createdAt) {
        this.userId = userId;
        this.personalInfoId = personalInfoId;
        this.displayName = displayName;
        this.createdAt = createdAt;
    }

    public String getUserId() { return userId; }
    public String getPersonalInfoId() { return personalInfoId; }
    public String getDisplayName() { return displayName; }
    public Instant getCreatedAt() { return createdAt; }
}
