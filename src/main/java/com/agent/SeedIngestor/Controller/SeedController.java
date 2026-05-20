package com.agent.SeedIngestor.Controller;


import com.agent.SeedIngestor.Service.GraphIngestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/seed")
public class SeedController {

    @Autowired
    private GraphIngestionService graphIngestionService;

    @PostMapping
    public String processArticle(@RequestParam(name = "query",required = false) String article) {

        graphIngestionService.processArticle(article);
        return "Success";
    }
}
