package org.example.cqrsesbooksamples.chapter03._63;

// ▶ 投影が登録イベントから作るユーザの照会結果。テストで内容を確認する
public class UserReadModel {
    private final String userId;
    private String name;
    private String email;

    public UserReadModel(String userId) {
        this.userId = userId;
    }

    public UserReadModel(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public void updateName(String name) { this.name = name; }
    public void updateEmail(String email) { this.email = email; }
}
