package home.dashboard.model;

import java.util.List;

public record LineStatusReport(List<LineGroup> problems, boolean anyGood, String updated) {}
