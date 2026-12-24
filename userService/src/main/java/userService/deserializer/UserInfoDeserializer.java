package userService.deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import userService.entities.UserInfoDto;

import java.util.Map;

public class UserInfoDeserializer implements Deserializer<UserInfoDto>{
    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {}

    @Override
    public UserInfoDto deserialize(String arg0, byte[] arg1) {
        ObjectMapper objectMapper = new ObjectMapper();
        UserInfoDto user = null;
        try{
            UserInfoDto userInfoDto = objectMapper.readValue(arg1, UserInfoDto.class);
        }
        catch(Exception e){
            System.out.println("Can not deserialize");
        }
        return user;
    }
    @Override
    public void close() {}

}
