package application

import users "github.com/naaaa0nn/cqrs-es-book-samples/02/go"

type Repository interface {
	Load(id string) (*users.User, error)
	Save(user *users.User) error
}

// Delete は集約を取得し、削除を依頼し、通った変更を保存する。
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
