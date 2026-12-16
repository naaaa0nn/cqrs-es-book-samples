// 紙面照合: 2.21
package org.example.cqrsesbooksamples.chapter02._2;

import java.util.Optional;


// ▶ 照会用の行の有無を返し、HTTP 入口で応答と404を分けられるようにする
// クエリ結果
public record FindUserQueryResult(Optional<UserDataModel> user) {}
