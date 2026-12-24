package userService.repository;

import org.springframework.stereotype.Repository;
import userService.entities.UserInfoDto;

@Repository
public class UserRepository extends CrudRepository<UserInfoDto, String>{
    UserInfoDto findByUserId(String userId);
}
