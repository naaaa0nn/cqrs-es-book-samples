// 紙面照合: 2.20
package org.example.cqrsesbooksamples.chapter02._2;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


// ▶ 投影からの保存・削除と照会からの検索が、同じ読み取り行に届く窓口
// ▶ @Repository：Spring に照会行の永続化窓口と示す。実装は Spring Data JPA が作る
@Repository
public interface UserDataModelRepository extends JpaRepository<UserDataModel, String>, JpaSpecificationExecutor<UserDataModel> {
    // 基本的なCRUD操作はJpaRepositoryから継承される
    // 必要に応じてカスタムクエリメソッドを追加できる
}
