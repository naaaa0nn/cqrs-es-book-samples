package org.example.cqrsesbooksamples.chapter03._33;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// ▶ HTTP の訂正を受け、投影にある参照 ID を使って別保管の個人情報を直す
// ▶ @RestController：Spring MVC が個人情報の訂正を受け、結果を応答にする
@RestController
// ▶ @RequestMapping：訂正対象を /users 配下で指定する
@RequestMapping("/users")
public class UserPersonalInfoController {
    private final PersonalInformationStore personalInfoStore;
    private final UserProjectionRepository userProjectionRepository;

    public UserPersonalInfoController(PersonalInformationStore personalInfoStore,
                                      UserProjectionRepository userProjectionRepository) {
        this.personalInfoStore = personalInfoStore;
        this.userProjectionRepository = userProjectionRepository;
    }

    // ▶ @PatchMapping：PATCH /users/{userId}/personal-info を部分訂正へ振り分ける
    @PatchMapping("/{userId}/personal-info")
    public ResponseEntity<Void> updatePersonalInfo(
            // ▶ @PathVariable：Spring MVC が URL の userId を引数に渡す。個人情報の参照先を探す
            @PathVariable String userId,
            // ▶ @RequestBody：HTTP 本文から訂正項目を PersonalInfoUpdateRequest に読む
            @RequestBody PersonalInfoUpdateRequest request) {

        var projection = userProjectionRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));

        var currentInfo = personalInfoStore.retrieve(projection.getPersonalInfoId())
            .orElseThrow(() -> new PersonalInfoNotFoundException(projection.getPersonalInfoId()));

        // ▶ 指定のある項目だけ採用し、残りは別保管先の現在値を使う
        var updatedInfo = new PersonalInformation(
            request.email() != null ? request.email() : currentInfo.email(),
            request.phoneNumber() != null ? request.phoneNumber() : currentInfo.phoneNumber(),
            request.address() != null ? request.address() : currentInfo.address()
        );

        // ▶ 同じ参照 ID の行を更新するため、登録履歴はそのまま参照に使える
        personalInfoStore.update(projection.getPersonalInfoId(), updatedInfo);

        return ResponseEntity.noContent().build();
    }
}
