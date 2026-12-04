package com.trash2cash;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

import com.trash2cash.accounts.SessionManager;
import com.trash2cash.accounts.UserStore;
import com.trash2cash.rules.ActionRule;
import com.trash2cash.rules.DisposeRule;
import com.trash2cash.rules.DonateRule;
import com.trash2cash.rules.RecycleRule;
import com.trash2cash.rules.RepairRule;
import com.trash2cash.rules.ReuseRule;
import com.trash2cash.rules.SellRule;
import com.trash2cash.rules.UpcycleRule;
import com.trash2cash.services.AnalysisService;
import com.trash2cash.services.GeminiApiClient;
import com.trash2cash.services.GeminiClassifier;
import com.trash2cash.services.GeminiRecommendationService;
import com.trash2cash.services.ImageSearchService;
import com.trash2cash.services.ItemClassifier;
import com.trash2cash.services.KeywordClassifier;
import com.trash2cash.services.NoImageSearch;
import com.trash2cash.services.RecommendationEnhancer;
import com.trash2cash.web.AppHandler;

/** Starts the Trash2Cash website. Run this class, then open http://localhost:8080 in your browser */
public class Main {

    public static void main(String[] args) throws IOException {

        // 1. the "brain" that finds the material (real AI if there is a key, if not the fake one)
        ItemClassifier keywordClassifier = new KeywordClassifier();
        ItemClassifier classifier = keywordClassifier;
        RecommendationEnhancer recommendationEnhancer = null;
        String aiMode = "fake AI (guesses from the description)";
        if (!ApiConfig.geminiKey().isEmpty()) {
            GeminiApiClient gemini = new GeminiApiClient(ApiConfig.geminiKey(), ApiConfig.geminiModel());
            classifier = new GeminiClassifier(gemini, keywordClassifier);
            recommendationEnhancer = new GeminiRecommendationService(gemini);
            aiMode = "Gemini (model " + ApiConfig.geminiModel() + ", recommendations enabled)";
        }

        // 2. example pictures
        ImageSearchService imageSearch = new NoImageSearch();
        String imageMode = "no pictures (empty boxes)";

        // 3. the rules, one for each action
        List<ActionRule> rules = new ArrayList<>();
        rules.add(new RecycleRule());
        rules.add(new ReuseRule());
        rules.add(new UpcycleRule());
        rules.add(new SellRule());
        rules.add(new DonateRule());
        rules.add(new RepairRule());
        rules.add(new DisposeRule());

        AnalysisService analysisService = new AnalysisService(classifier, rules, imageSearch, recommendationEnhancer);

        // 4. accounts (users are saved in data/users.txt)
        UserStore userStore = new UserStore("data/users.txt");
        SessionManager sessions = new SessionManager();

        // 5. start the server (only this computer can open it, because of 0.0.0.0)
        int port = ApiConfig.port();
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", new AppHandler(userStore, sessions, analysisService));
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("Trash2Cash is running: http://localhost:" + port);
        System.out.println("Identifying items with: " + aiMode);
        System.out.println("Example pictures from: " + imageMode);
    }
}
