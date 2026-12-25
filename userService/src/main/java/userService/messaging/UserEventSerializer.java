package userService.messaging;

import org.apache.kafka.common.serialization.Serializer;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import userService.dto.UserEvent;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Boot 4 / Jackson 3 mapper handles java.time.Instant natively. */
public class UserEventSerializer implements Serializer<UserEvent> {

    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder().build();

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
    }

    @Override
    public byte[] serialize(String topic, UserEvent data) {
        if (data == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(data).getBytes(StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize UserEvent", e);
        }
    }

    @Override
    public void close() {
    }
}