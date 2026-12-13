package operations

import (
	"crypto/aes"
	"crypto/cipher"
	"errors"
	"io"
)

var (
	// ErrKeyMissing は鍵がなく個人情報を復号できないことを示す。公式 _35 の KeyVault.requireKey の失敗に当たる。
	ErrKeyMissing = errors.New("イベントの鍵が見つかりません")
	// ErrKeyExists は消去済みの主体 ID も含めて鍵の再発行を拒む独自ルール。公式 _35 の KeyVault との相違点。
	ErrKeyExists = errors.New("使用済みの鍵IDです")
	// ErrInvalidEvent は復号に必要な情報が欠けた記録を示す。公式 _35 の KeyVault.decrypt が扱う不正な暗号データに対応する。
	ErrInvalidEvent = errors.New("暗号文の形式が不正です")
)

// Registered は暗号化済みデータと鍵の検索に使う識別子を持つ事実。公式 _35 の UserRegisteredEvent に当たる。
type Registered struct {
	SubjectID  string
	Ciphertext []byte
}

// Vault は主体ごとの鍵をイベントと別に管理する模型。公式 _35 の KeyVault に対応する。
type Vault struct {
	keys   map[string][32]byte
	used   map[string]bool
	random io.Reader
}

// NewVault は乱数源を受け取って鍵管理を用意する。公式 _35 の KeyVault が内部に持つ乱数生成を注入に置き換えた形。
func NewVault(random io.Reader) *Vault {
	return &Vault{keys: make(map[string][32]byte), used: make(map[string]bool), random: random}
}

// Register は新しい鍵を作り、個人情報を暗号化した事実を返す。公式 _35 の User.create と KeyVault.encrypt に当たる。
// 主体 ID を追加認証データに使い、別の主体に暗号文を転用できないようにする。
func (v *Vault) Register(subjectID, name string) (Registered, error) {
	if v.used[subjectID] {
		return Registered{}, ErrKeyExists
	}
	var key [32]byte
	if _, err := io.ReadFull(v.random, key[:]); err != nil {
		return Registered{}, err
	}
	aead := aesGCM(key)
	nonce := make([]byte, aead.NonceSize())
	if _, err := io.ReadFull(v.random, nonce); err != nil {
		return Registered{}, err
	}
	sealed := aead.Seal(nonce, nonce, []byte(name), []byte(subjectID))
	v.keys[subjectID] = key
	v.used[subjectID] = true
	return Registered{SubjectID: subjectID, Ciphertext: sealed}, nil
}

// ReadName は履歴の暗号文を現在の鍵で読めるか確かめる。公式 _35 の KeyVault.decrypt に対応する。
func (v *Vault) ReadName(event Registered) (string, error) {
	key, found := v.keys[event.SubjectID]
	if !found {
		return "", ErrKeyMissing
	}
	aead := aesGCM(key)
	size := aead.NonceSize()
	if len(event.Ciphertext) < size+aead.Overhead() {
		return "", ErrInvalidEvent
	}
	plain, err := aead.Open(nil, event.Ciphertext[:size], event.Ciphertext[size:], []byte(event.SubjectID))
	return string(plain), err
}

// Erase は保存した事実から分離した鍵参照を外す。公式 _35 の KeyVault.deleteKey に当たる。
func (v *Vault) Erase(subjectID string) {
	delete(v.keys, subjectID)
}

// aesGCM はイベントの個人情報を暗号化、復号する暗号方式を用意する。公式 _35 の KeyVault.encrypt と decrypt に対応する。
func aesGCM(key [32]byte) cipher.AEAD {
	// AES-256 の鍵長と標準の GCM パラメータは固定。
	block, err := aes.NewCipher(key[:])
	if err != nil {
		panic(err)
	}
	aead, err := cipher.NewGCM(block)
	if err != nil {
		panic(err)
	}
	return aead
}
