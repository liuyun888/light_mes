package cn.c2p.mes.framework.common.util.json.databind;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * LocalDateTime 反序列化器：同时支持毫秒时间戳与 "yyyy-MM-dd HH:mm:ss" 字符串，
 * 便于前端传 Long 时间戳时后端能正确解析。
 */
public class LocalDateTimeDeserializerSupportTimestamp extends JsonDeserializer<LocalDateTime> {

    public static final LocalDateTimeDeserializerSupportTimestamp INSTANCE =
            new LocalDateTimeDeserializerSupportTimestamp();

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonToken t = p.getCurrentToken();
        if (t == JsonToken.VALUE_NUMBER_INT || t == JsonToken.VALUE_NUMBER_FLOAT) {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(p.getLongValue()), ZoneId.systemDefault());
        }
        if (t == JsonToken.VALUE_STRING) {
            String s = p.getText().trim();
            if (s.isEmpty()) {
                return null;
            }
            return LocalDateTime.parse(s, FORMATTER);
        }
        if (t == JsonToken.VALUE_NULL) {
            return null;
        }
        return (LocalDateTime) ctxt.handleUnexpectedToken(LocalDateTime.class, p);
    }
}
