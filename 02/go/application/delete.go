package application

import users "github.com/naaaa0nn/cqrs-es-book-samples/02/go"

// Repository はユースケースが集約の取得と保存を依頼する口。公式 _02 では Axon が対象集約の読み込みと変更の保存を担う。
type Repository interface {
	Load(id string) (*users.User, error)
	Save(user *users.User) error
}

// Delete は集約を取得し、削除を一度だけ依頼し、通った変更を保存する。集約への依頼は公式 _02 の UserAggregate.handle に対応する。
func Delete(repo Repository, id string) error {
	user, err := repo.Load(id)
	if err != nil {
		return err
	}
	if err := user.Delete(); err != nil {
		return err
	}
	return repo.Save(user)
}
