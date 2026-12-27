package home.dashboard.model.rail;

import java.util.List;

public record TrainService(String std, String etd, List<RailDestination> destination) {}
