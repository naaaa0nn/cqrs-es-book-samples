// 検証補助: 3.33
package org.example.cqrsesbooksamples.chapter03._21;

import java.time.LocalDate;

import org.axonframework.serialization.SimpleSerializedType;
import org.axonframework.serialization.upcasting.event.IntermediateEventRepresentation;
import org.axonframework.serialization.upcasting.event.SingleEventUpcaster;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;


// ▶ 二段階変換の後段。中間版の登録イベントを新しい項目構成へ移す
public class UserRegisteredEventV1_1ToV2Upcaster extends SingleEventUpcaster {
    private static final SimpleSerializedType TARGET_TYPE =
            new SimpleSerializedType("com.example.UserRegisteredEvent", "1.1");

    // ▶ @Override：親の canUpcast を実装する印。型名が一致する版1.1の登録イベントを選ぶ
    @Override
    protected boolean canUpcast(IntermediateEventRepresentation representation) {
        return TARGET_TYPE.equals(representation.getType());
    }

    // ▶ @Override：親の doUpcast を実装する印。版1.1の JSON を版2.0の項目に変換する
    @Override
    protected IntermediateEventRepresentation doUpcast(IntermediateEventRepresentation representation) {
        return representation.upcastPayload(
            new SimpleSerializedType("com.example.UserRegisteredEvent", "2.0"),
            JsonNode.class,
            node -> {
                ObjectNode objNode = (ObjectNode) node;
                // ▶ password の値は同じまま名称を変え、旧データに無い誕生日を補う
                objNode.set("passwordHash", objNode.remove("password"));
                objNode.put("birthDate", LocalDate.of(1900, 1, 1).toString());
                return objNode;
            }
        );
    }
}
