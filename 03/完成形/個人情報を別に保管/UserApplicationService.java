// 紙面照合: 3.38
package org.example.cqrsesbooksamples.chapter03._33;

import java.util.Optional;

import org.springframework.stereotype.Service;


// ▶ 投影の表示情報と別保管の個人情報を組み合わせ、ユーザの詳細を返す
// ▶ @Service：Spring がユーザの詳細を組み立てる部品を管理する
@Service
public class UserApplicationService {
    private final UserProjectionRepository userProjectionRepository;
    private final PersonalInformationStore personalInfoStore;

    public UserApplicationService(UserProjectionRepository userProjectionRepository,
                           PersonalInformationStore personalInfoStore) {
        this.userProjectionRepository = userProjectionRepository;
        this.personalInfoStore = personalInfoStore;
    }

    // ▶ 照会行が無ければ結果は空になる。照会行があれば参照先も調べる
    public Optional<UserDetailDTO> getUserDetail(String userId) {
        var projection = userProjectionRepository.findById(userId);

        return projection.map(p -> {
            // ▶ 投影が保存した参照 ID で、現在の個人情報を引く
            var personalInfo = personalInfoStore.retrieve(p.getPersonalInfoId());

            return personalInfo.map(info -> new UserDetailDTO(
                p.getUserId(),
                p.getDisplayName(),
                info.email(),
                info.phoneNumber(),
                info.address(),
                p.getCreatedAt()
            )).orElse(new UserDetailDTO(
                p.getUserId(),
                p.getDisplayName(),
                null,  // 個人情報が削除されている場合
                null,
                null,
                p.getCreatedAt()
            ));
        });
    }
}
