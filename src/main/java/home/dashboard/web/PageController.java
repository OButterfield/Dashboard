package home.dashboard.web;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import home.dashboard.departures.DepartureSource;
import home.dashboard.lines.LineStatusService;
import home.dashboard.weather.WeatherProperties;
import home.dashboard.weather.WeatherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    private final WeatherService weather;
    private final WeatherProperties location;
    private final DepartureSource departures;
    private final LineStatusService lines;

    private final Effects effects;

    public PageController(Effects effects, WeatherService weather, WeatherProperties location, DepartureSource departures,
                          LineStatusService lines) {
        this.departures = departures;
        this.lines = lines;
        this.effects = effects;
        this.weather = weather;
        this.location = location;
    }

    @GetMapping("/")
    public String page(Model model) {
        var now = ZonedDateTime.now(ZoneId.of("Europe/London"));
        model.addAttribute("time", now.format(DateTimeFormatter.ofPattern("HH:mm")));
        model.addAttribute("date", now.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.UK)));
        model.addAttribute("place", location.name());
        model.addAttribute("weather", weather.latest());
        model.addAttribute("title", departures.title());
        model.addAttribute("departures", departures.next());
        model.addAttribute("departuresUpdated", departures.updated());
        model.addAttribute("status", lines.latest());
        model.addAttribute("effect", effects.current(now.toLocalDate()));
        model.addAttribute("flakes", effects.flakes(now.toEpochSecond()));
        return "dashboard";
    }
}
