package com.orderdomain.fix;

import com.orderdomain.constant.FixTag;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class FixParser {

    private static final String SOH = "\u0001";

    public boolean parseFixMessage(String rawFixMessage) {
        List<String> tagValueList = List.of(rawFixMessage.split(SOH));
        for (String tagValue: tagValueList) {
            Map<Integer, String> tagValueMap = parseTagValue(tagValue);

            switch (tagValueMap.keySet().iterator().next()) {
                case FixTag.ACCOUNT -> {
                    break;
                }
            }
        }

        return true;
    }

    public Map<Integer, String> parseTagValue(String tagValue) {
        if (!tagValue.contains("=")) return null;

        List<String> tagValueList  =  List.of(tagValue.split("="));
        if (tagValueList.size() != 2) return null;
        return Map.of(Integer.parseInt(tagValueList.getFirst()), tagValueList.getLast());
    }
}
