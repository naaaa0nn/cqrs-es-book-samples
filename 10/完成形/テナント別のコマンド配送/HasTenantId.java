package org.example.cqrsesbooksamples.chapter10._08;

// ▶ 配送側がコマンドからテナント ID を取得するための契約
public interface HasTenantId {
    String getTenantId();
}
