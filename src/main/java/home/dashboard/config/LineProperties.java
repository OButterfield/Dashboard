package home.dashboard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

@ConfigurationProperties("dashboard.lines")
public record LineProperties(List<String> show) {}
