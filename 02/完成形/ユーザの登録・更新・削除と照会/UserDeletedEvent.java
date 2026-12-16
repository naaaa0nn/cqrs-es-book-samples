// 紙面照合: 2.39
package org.example.cqrsesbooksamples.chapter02._2;


// ▶ 削除が成立した事実。集約は削除済みになり、投影は照会行を消す
public record UserDeletedEvent(
    String userId
) implements UserEvent {
}
