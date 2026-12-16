// 紙面照合: 4.13
package org.example.cqrsesbooksamples.chapter04._01;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


// ▶ 文書の照会行を読み書きし、DB 上で評価件数を一件ずつ増減する
// ▶ @Repository：文書の保存と評価件数の集計を担う、このリポジトリが Spring の永続化部品であることを示す
@Repository
public interface DocumentViewRepository extends JpaRepository<DocumentView, String> {
    // ▶ @Modifying：Spring Data JPA が件数加算の JPQL を更新文として実行する
    @Modifying
    // ▶ @Query：このメソッドが実行する JPQL を指定する。文書の helpfulCount を 1 増やす
    @Query("UPDATE DocumentView v SET v.helpfulCount = v.helpfulCount + 1 WHERE v.documentId = :documentId")
    int incrementHelpfulCount(String documentId);

    // ▶ @Modifying：Spring Data JPA が件数減算の JPQL を更新文として実行する
    @Modifying
    // ▶ @Query：このメソッドが実行する JPQL を指定する。文書の helpfulCount を 1 減らす
    @Query("UPDATE DocumentView v SET v.helpfulCount = v.helpfulCount - 1 WHERE v.documentId = :documentId")
    int decrementHelpfulCount(String documentId);
}
