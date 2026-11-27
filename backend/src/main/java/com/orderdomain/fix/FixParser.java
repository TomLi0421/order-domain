package com.orderdomain.fix;

import com.orderdomain.constant.FixTag;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class FixParser {

    private static final String FIX_DELIMITER_REGEX = "[\u0001|]";

    public Map<Integer, List<String>> parseFixMessage(String rawFixMessage) {
        final Map<Integer, List<String>> tagValueMap = new HashMap<>();
        if (rawFixMessage.isBlank()) return tagValueMap;

        // Split the tag value pair
        List<String> tagValueList = List.of(rawFixMessage.split(FIX_DELIMITER_REGEX));

        for (String tagValue: tagValueList) {
            if (!tagValue.contains("=")) continue;
            String[] tagWithValue = tagValue.split("=", 2);

            if (tagWithValue.length < 2) continue;

            try {
                int tag = Integer.parseInt(tagWithValue[0].trim());
                if (!FixTag.SUPPORTED_TAG.contains(tag)) throw new RuntimeException("Tag not defined for this message type");
                String value = tagWithValue[1].trim();

                tagValueMap.computeIfAbsent(tag, k -> new ArrayList<>()).add(value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        return tagValueMap;
    }

    // TODO: assume no repeated tag will be store
    public String getFixMessageByTag(Map<Integer, List<String>> tagValueMap, int fixTag) {
        List<String> values = tagValueMap.get(fixTag);
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.getFirst();
    }
}
