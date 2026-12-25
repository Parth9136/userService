package userService.messaging;

import org.apache.kafka.common.serialization.Deserializer;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import userService.dto.UserEvent;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Boot 4 / Jackson 3 mapper handles java.time.Instant natively. */
public class UserEventDeserializer implements Deserializer<UserEvent> {

    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder().build();

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
    }

    @Override
    public UserEvent deserialize(String topic, byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(new String(data, StandardCharsets.UTF_8), UserEvent.class);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot deserialize UserEvent", e);
        }
    }

    @Override
    public void close() {
    }
}