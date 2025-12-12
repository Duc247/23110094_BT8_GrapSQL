package vn.Duc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Simple MVC controller to forward root requests to the main page.
 */
@Controller
public class PageController {

    /**
     * Handles GET requests for the application root and returns the index page.
     */
    @GetMapping({"/", "/index"})
    public String index() {
        // Resolve to src/main/resources/templates/index.html
        return "index";
    }
}