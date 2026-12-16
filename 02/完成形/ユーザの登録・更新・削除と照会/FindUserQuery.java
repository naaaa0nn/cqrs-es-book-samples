// 紙面照合: 2.21
package org.example.cqrsesbooksamples.chapter02._2;


// ▶ GET で受け取った ID を、照会用の行を探すハンドラへ渡す
// ユーザ検索クエリ
public record FindUserQuery(String userId) {}
