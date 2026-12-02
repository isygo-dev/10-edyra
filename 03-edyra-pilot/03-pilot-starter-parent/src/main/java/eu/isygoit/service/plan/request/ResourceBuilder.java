package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.Resource;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ResourceBuilder {

    private ResourceBuilder() {
    }

    public static Resource build(String id, String type, String name, String calendarId,
                                 Integer maxLoadTicks, Integer capacity, Set<String> tags) {
        return new Resource(id, type, name, capacity, Set.of(), tags, calendarId, List.of(),
                null, null, maxLoadTicks, null, Map.of());
    }
}
