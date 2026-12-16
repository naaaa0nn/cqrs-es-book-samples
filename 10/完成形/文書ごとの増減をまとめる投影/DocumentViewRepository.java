package org.example.cqrsesbooksamples.chapter10._11;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

// ▶ 投影が文書行を作り、集計した増減を文書 ID ごとに書き込む窓口
public interface DocumentViewRepository extends JpaRepository<DocumentView, String> {
    // flushAutomatically: 同じバッチ内のsave（行の新規作成）をUPDATE実行前にDBへ反映させる
    // ▶ @Modifying：Spring Data JPA が指定の JPQL を更新として実行し、更新件数を返す
    @Modifying(flushAutomatically = true)
    // ▶ @Query：このメソッドで実行する JPQL を指定し、指定文書の件数に集計した差分を足す
    @Query("UPDATE DocumentView v SET v.helpfulCount = v.helpfulCount + :delta WHERE v.documentId = :documentId")
    int addToHelpfulCount(String documentId, int delta);
}
