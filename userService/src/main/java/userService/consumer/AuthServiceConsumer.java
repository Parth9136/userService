package userService.consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import userService.repository.UserRepository;

public class AuthServiceConsumer {

    private UserRepository userRepository;

    @Autowired
    AuthServiceConsumer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @KafkaListener(topic = "",groupId = "")
    public void listen(Object eventData){
        try{

        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
}
