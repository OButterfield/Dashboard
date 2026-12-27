package home.dashboard.lines;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Bound from dashboard.lines in config/application.yml */
@ConfigurationProperties("dashboard.lines")
public record LineProperties(List<String> show) {}
