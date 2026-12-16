// 紙面照合: 4.4
package org.example.cqrsesbooksamples.chapter04._01;


// ▶ 文書 ID と利用者 ID を合わせ、一人分の評価の識別に使う
public record HelpfulId(String documentId, String userId) {
    // ▶ @Override：親の toString を上書きする印。評価 ID を「文書ID_利用者ID」で返す
    @Override
    public String toString() {
        return documentId + "_" + userId;
    }
}
