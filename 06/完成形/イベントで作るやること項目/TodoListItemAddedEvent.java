// 紙面照合: 6.24
package org.example.cqrsesbooksamples.chapter06._30;


// ▶ リストに追加された項目の ID と文面を残し、項目の作成依頼にも使える
public record TodoListItemAddedEvent(String todoListId, String itemId, String text) {}
