package home.dashboard.model.tfl;

import java.util.List;

public record TflLine(String id, String name, List<TflLineStatus> lineStatuses) {}
