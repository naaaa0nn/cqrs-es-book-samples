// 検証補助: 3.33
package org.example.cqrsesbooksamples.chapter03._21;

import org.axonframework.serialization.SimpleSerializedType;
import org.axonframework.serialization.upcasting.event.IntermediateEventRepresentation;
import org.axonframework.serialization.upcasting.event.SingleEventUpcaster;

import com.fasterxml.jackson.databind.JsonNode;


// ▶ 二段階変換の前段。登録の JSON は保ち、版番号だけ1.1に進める
public class UserRegisteredEventV1ToV1_1Upcaster extends SingleEventUpcaster {
    private static final SimpleSerializedType TARGET_TYPE =
            new SimpleSerializedType("com.example.UserRegisteredEvent", "1.0");

    // ▶ @Override：親の canUpcast を実装する印。型名が一致する版1.0の登録イベントを選ぶ
    @Override
    protected boolean canUpcast(IntermediateEventRepresentation representation) {
        return TARGET_TYPE.equals(representation.getType());
    }

    // ▶ @Override：親の doUpcast を実装する印。JSON を保ち、後段が読む版1.1へ進める
    @Override
    protected IntermediateEventRepresentation doUpcast(IntermediateEventRepresentation representation) {
        return representation.upcastPayload(
            new SimpleSerializedType("com.example.UserRegisteredEvent", "1.1"),
            JsonNode.class,
            node -> node
        );
    }
}
