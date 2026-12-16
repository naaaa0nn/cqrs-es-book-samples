// 紙面照合: 3.34
package org.example.cqrsesbooksamples.chapter03._30;

import org.axonframework.serialization.SimpleSerializedType;
import org.axonframework.serialization.upcasting.event.IntermediateEventRepresentation;
import org.axonframework.serialization.upcasting.event.SingleEventUpcaster;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;


// ▶ 前段で版番号を付けた登録イベントを、後段が読む版2にそろえる
// ▶ @Component：Spring が版1から2への変換器を登録する
@Component
// ▶ @Order：Spring の順序指定で、版1から2への変換を番号1の変換器より後にする
@Order(2)
public class UserRegisteredEventUpcasterV1ToV2 extends SingleEventUpcaster {
    // Revision 1 から Revision 2 への変換

    // ▶ @Override：親の canUpcast を実装する印。型名が一致する版1の登録イベントを選ぶ
    @Override
    protected boolean canUpcast(IntermediateEventRepresentation representation) {
        return "com.example.UserRegisteredEvent".equals(representation.getType().getName())
            && "1".equals(representation.getType().getRevision());
    }

    // ▶ @Override：親の doUpcast を実装する印。JSON を保ち、版番号を2にする
    @Override
    protected IntermediateEventRepresentation doUpcast(IntermediateEventRepresentation representation) {
        return representation.upcastPayload(
            new SimpleSerializedType("com.example.UserRegisteredEvent", "2"),
            JsonNode.class,
            node -> node
        );
    }
}
