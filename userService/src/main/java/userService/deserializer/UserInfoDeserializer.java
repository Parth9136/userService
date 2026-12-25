//package userService.deserializer;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import userService.entities.UserInfoDto;
//
//import java.util.Map;
//
//public class UserInfoDeserializer implements Deserializer<UserInfoDto>{
//    @Override
//    public void configure(Map<String, ?> configs, boolean isKey) {}
//
//    @Override
//    public UserInfoDto deserialize(String arg0, byte[] arg1) {
//        ObjectMapper objectMapper = new ObjectMapper();
//        UserInfoDto user = null;
//        try{
//            UserInfoDto userInfoDto = objectMapper.readValue(arg1, UserInfoDto.class);
//        }
//        catch(Exception e){
//            System.out.println("Can not deserialize");
//        }
//        return user;
//    }
//    @Override
//    public void close() {}
//
//}


package userService.deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Deserializer;
import userService.entities.UserInfoDto;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class UserInfoDeserializer implements Deserializer<UserInfoDto> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
    }

    @Override
    public UserInfoDto deserialize(String topic, byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(new String(data, StandardCharsets.UTF_8), UserInfoDto.class);
        } catch (Exception e) {
            System.err.println("Cannot deserialize UserInfoDto: " + e.getMessage());
            throw new IllegalStateException("Cannot deserialize UserInfoDto", e);
        }
    }

    @Override
    public void close() {
    }
}