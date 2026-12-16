// 紙面照合: 3.34
package org.example.cqrsesbooksamples.chapter03._30;

import org.axonframework.serialization.SimpleSerializedType;
import org.axonframework.serialization.upcasting.event.IntermediateEventRepresentation;
import org.axonframework.serialization.upcasting.event.SingleEventUpcaster;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;


// ▶ 版番号の無い登録イベントを、次の変換が受け取れる形式にそろえる
// ▶ @Component：Spring が無印から1への変換器を登録する
@Component
// ▶ @Order：Spring の順序指定で、無印から1への変換を番号2の変換器より先にする
@Order(1)
public class UserRegisteredEventUpcasterToV1 extends SingleEventUpcaster {
    // 無印から Revision 1 への変換

    // ▶ @Override：親の canUpcast を実装する印。型名が一致し、版番号が無い登録イベントを選ぶ
    @Override
    protected boolean canUpcast(IntermediateEventRepresentation representation) {
        return "com.example.UserRegisteredEvent".equals(representation.getType().getName())
            && representation.getType().getRevision() == null;
    }

    // ▶ @Override：親の doUpcast を実装する印。JSON を保ち、版番号を1にする
    @Override
    protected IntermediateEventRepresentation doUpcast(IntermediateEventRepresentation representation) {
        return representation.upcastPayload(
            new SimpleSerializedType("com.example.UserRegisteredEvent", "1"),
            JsonNode.class,
            node -> node
        );
    }
}
