package operations

import (
	"crypto/aes"
	"crypto/cipher"
	"errors"
	"io"
)

var (
	ErrKeyMissing   = errors.New("イベントの鍵が見つかりません")
	ErrKeyExists    = errors.New("使用済みの鍵IDです")
	ErrInvalidEvent = errors.New("暗号文の形式が不正です")
)

type Registered struct {
	SubjectID  string
	Ciphertext []byte
}

// Vault は主体ごとに鍵を分ける単一実行者向けの模型。
type Vault struct {
	keys   map[string][32]byte
	used   map[string]bool
	random io.Reader
}

func NewVault(random io.Reader) *Vault {
	return &Vault{keys: make(map[string][32]byte), used: make(map[string]bool), random: random}
}

// Register は新しい主体専用の鍵と nonce を生成し、個人情報を暗号化する。
// 主体IDを追加認証データに使い、別の主体に暗号文を転用できないようにする。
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

func (v *Vault) Erase(subjectID string) {
	delete(v.keys, subjectID)
}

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
