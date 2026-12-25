//package userService.repository;
//
//import org.springframework.stereotype.Repository;
//import userService.entities.UserInfoDto;
//
//@Repository
//@EnableJpaRepositories
//public interface UserRepository extends CrudRepository<UserInfoDto, String>{
//    UserInfoDto findByUserId(String userId);
//}


package userService.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import userService.entities.UserInfoDto;

@Repository
public interface UserRepository extends CrudRepository<UserInfoDto, String> {
    UserInfoDto findByUserId(String userId);
}