//package userService.consumer;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.kafka.annotation.KafkaListener;
//import userService.repository.UserRepository;
//
//public class AuthServiceConsumer {
//
//    private UserRepository userRepository;
//
//    @Autowired
//    AuthServiceConsumer(UserRepository userRepository) {
//        this.userRepository = userRepository;
//    }
//
//    @KafkaListener(topic = "",groupId = "")
//    public void listen(Object eventData){
//        try{
//
//        }
//        catch (Exception e){
//            e.printStackTrace();
//        }
//    }
//}


package userService.consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import userService.entities.UserInfoDto;
import userService.repository.UserRepository;

@Component
public class AuthServiceConsumer {

    private final UserRepository userRepository;

    @Autowired
    AuthServiceConsumer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @KafkaListener(
            topics = "${spring.kafka.topic.name}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void listen(UserInfoDto userInfoDto) {
        try {
            if (userInfoDto == null || userInfoDto.getUserId() == null) {
                System.err.println("Ignoring invalid user event");
                return;
            }
            if (userRepository.findByUserId(userInfoDto.getUserId()) != null) {
                System.out.println("User already exists in user service: " + userInfoDto.getUserId());
                return;
            }
            userRepository.save(userInfoDto);
            System.out.println("Saved user in user service: " + userInfoDto.getUserId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}