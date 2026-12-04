package com.trash2cash;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.trash2cash.accounts.PasswordHasher;
import com.trash2cash.accounts.UserStore;
import com.trash2cash.material.MaterialFactory;
import com.trash2cash.model.ItemCondition;
import com.trash2cash.model.ProfitResult;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;
import com.trash2cash.rules.ActionRule;
import com.trash2cash.rules.DisposeRule;
import com.trash2cash.rules.DonateRule;
import com.trash2cash.rules.RecycleRule;
import com.trash2cash.rules.RepairRule;
import com.trash2cash.rules.ReuseRule;
import com.trash2cash.rules.SellRule;
import com.trash2cash.rules.UpcycleRule;
import com.trash2cash.services.ItemAnalysis;
import com.trash2cash.services.AnalysisService;
import com.trash2cash.services.ClassificationException;
import com.trash2cash.services.GeminiApiClient;
import com.trash2cash.services.GeminiClassifier;
import com.trash2cash.services.GeminiRecommendationService;
import com.trash2cash.services.KeywordClassifier;
import com.trash2cash.services.NoImageSearch;
import com.trash2cash.services.ProfitCalculator;
import com.trash2cash.web.ResultJson;
import com.trash2cash.web.ResultMapper;
import com.trash2cash.web.MultipartParser;
import com.trash2cash.web.MultipartPart;
import com.trash2cash.web.PhotoCheck;

/**
 * A simple test program (no test library needed). Run it, and read the lines.
 * Every line starts with "ok" or "FAILED".
 */
public class SelfCheck {

    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        checkPasswords();
        checkUsers();
        checkMultipart();
        checkPhotoTypes();
        checkClassifier();
        checkAnalysis();
        checkValue();
        checkProfit();
        checkApiParsing();
        checkRecommendationFallbackLogging();
        checkMappingAndJson();

        System.out.println();
        if (failures == 0) {
            System.out.println("ALL CHECKS PASSED");
        } else {
            System.out.println(failures + " CHECK(S) FAILED");
            System.exit(1);
        }
    }

    private static void check(boolean condition, String what) {
        if (condition) {
            System.out.println("ok      " + what);
        } else {
            System.out.println("FAILED  " + what);
            failures++;
        }
    }

    private static List<ActionRule> allRules() {
        List<ActionRule> rules = new ArrayList<>();
        rules.add(new RecycleRule());
        rules.add(new ReuseRule());
        rules.add(new UpcycleRule());
        rules.add(new SellRule());
        rules.add(new DonateRule());
        rules.add(new RepairRule());
        rules.add(new DisposeRule());
        return rules;
    }

    private static boolean hasAction(ItemAnalysis result, String action) {
        for (Recommendation rec : result.getRecommendations()) {
            if (rec.getAction().equals(action)) return true;
        }
        return false;
    }

    private static Recommendation recommendationFor(ItemAnalysis result, String action) {
        for (Recommendation recommendation : result.getRecommendations()) {
            if (recommendation.getAction().equals(action)) {
                return recommendation;
            }
        }
        return null;
    }

    private static void checkPasswords() {
        PasswordHasher hasher = new PasswordHasher();
        String salt = hasher.newSalt();
        String hash = hasher.hash("secret-password", salt);
        check(hasher.matches("secret-password", salt, hash), "right password matches");
        check(!hasher.matches("wrong-password", salt, hash), "wrong password does not match");
        check(!hash.contains("secret"), "the hash does not contain the password");
        check(!hasher.newSalt().equals(hasher.newSalt()), "two salts are different");
    }

    private static void checkUsers() throws Exception {
        Path file = Files.createTempFile("users", ".txt");
        Files.delete(file);
        UserStore store = new UserStore(file.toString());
        check(store.register("Ana", "Ana@Example.com", "password123", "password123") == null, "sign up works");
        check(store.register("Ana", "ana@example.com", "password123", "password123") != null, "same email twice is refused");
        check(store.register("Bob", "bob@example.com", "short", "short") != null, "short password is refused");
        check(store.register("Bob", "bob@example.com", "password123", "password999") != null, "different confirm is refused");
        check(store.register("Bob", "not-an-email", "password123", "password123") != null, "bad email is refused");
        check(store.login("ana@example.com", "password123") != null, "login works (email is not case sensitive)");
        check(store.login("ana@example.com", "wrongpassword") == null, "wrong password refused");
        check(store.login("nobody@example.com", "password123") == null, "unknown email refused");

        String saved = Files.readString(file);
        check(!saved.contains("password123"), "the real password is NOT saved in the file");

        UserStore reloaded = new UserStore(file.toString());
        check(reloaded.login("ana@example.com", "password123") != null, "users are still there after a restart");
        Files.deleteIfExists(file);
    }

    private static void checkMultipart() throws Exception {
        // a fake file with the tricky bytes: line breaks and the word "--boundary" inside
        byte[] photo = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 13, 10, 13, 10, 45, 45, 0, 1, 2};
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        String b = "XyZ123";
        out.write(("--" + b + "\r\nContent-Disposition: form-data; name=\"description1\"\r\n\r\nPlastic bottle\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(("--" + b + "\r\nContent-Disposition: form-data; name=\"photo1\"; filename=\"a.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(photo);
        out.write(("\r\n--" + b + "\r\nContent-Disposition: form-data; name=\"weight1\"\r\n\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(("--" + b + "--\r\n").getBytes(StandardCharsets.UTF_8));

        List<MultipartPart> parts = MultipartParser.parse(out.toByteArray(), "multipart/form-data; boundary=" + b);
        check(parts.size() == 3, "multipart: found 3 parts");
        check(parts.get(0).getName().equals("description1") && parts.get(0).getText().equals("Plastic bottle"), "multipart: text field");
        check(parts.get(1).getFileName().equals("a.jpg") && java.util.Arrays.equals(parts.get(1).getBytes(), photo), "multipart: file bytes are exactly the same");
        check(parts.get(2).getName().equals("weight1") && parts.get(2).getBytes().length == 0, "multipart: empty field");
    }

    private static void checkPhotoTypes() {
        byte[] jpeg = new byte[20]; jpeg[0] = (byte) 0xFF; jpeg[1] = (byte) 0xD8; jpeg[2] = (byte) 0xFF;
        byte[] png = new byte[20]; png[0] = (byte) 0x89; png[1] = 'P'; png[2] = 'N'; png[3] = 'G';
        byte[] text = "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8);
        check("image/jpeg".equals(PhotoCheck.detectType(jpeg)), "photo check: JPEG");
        check("image/png".equals(PhotoCheck.detectType(png)), "photo check: PNG");
        check(PhotoCheck.detectType(text) == null, "photo check: a text file pretending to be a photo is refused");
    }

    private static void checkClassifier() throws Exception {
        KeywordClassifier classifier = new KeywordClassifier();
        check(classifier.classify(new WasteItem("Empty plastic water bottle", ItemCondition.GOOD, true)).equals("PLASTIC"), "classifier: plastic bottle");
        check(classifier.classify(new WasteItem("Old phone with cracked screen", ItemCondition.BROKEN, false)).equals("ELECTRONIC"), "classifier: phone");
        check(classifier.classify(new WasteItem("Glass bottle", ItemCondition.GOOD, true)).equals("GLASS"), "classifier: glass bottle is GLASS, not plastic");
        check(classifier.classify(new WasteItem("Soda cans", ItemCondition.FAIR, true)).equals("METAL"), "classifier: cans (plural)");
        boolean refused = false;
        try {
            classifier.classify(new WasteItem("Mystery thing", ItemCondition.GOOD, true));
        } catch (ClassificationException e) {
            refused = true;
        }
        check(refused, "classifier: unknown item is not guessed");

        GeminiApiClient textReturningGemini = new GeminiApiClient("", "") {
            @Override
            public String generateText(String prompt, WasteItem item) {
                return "PAPER";
            }
        };
        WasteItem photoOnly = new WasteItem("", ItemCondition.GOOD, true);
        photoOnly.setPhoto(new byte[]{1, 2, 3}, "image/jpeg");
        GeminiClassifier photoClassifier = new GeminiClassifier(textReturningGemini, classifier);
        check(photoClassifier.classify(photoOnly).equals("PAPER"),
                "classifier: Gemini text classifies a photo without a description");
    }

    private static void checkAnalysis() {
        AnalysisService service = new AnalysisService(new KeywordClassifier(), allRules(), new NoImageSearch());

        ItemAnalysis bottle = service.analyze(new WasteItem("Plastic water bottle", ItemCondition.GOOD, true));
        check(bottle.isIdentified() && hasAction(bottle, "Recycle") && hasAction(bottle, "Reuse")
                && hasAction(bottle, "Upcycle") && hasAction(bottle, "Sell") && hasAction(bottle, "Donate"),
                "good plastic bottle: recycle, reuse, upcycle, sell, donate");
        check(!hasAction(bottle, "Dispose properly") && !hasAction(bottle, "Repair"), "good plastic bottle: no dispose, no repair");
        check(bottle.getNote() == null, "no warning when the user is right");

        ItemAnalysis plasticBag = service.analyze(new WasteItem("Plastic shopping bag", ItemCondition.GOOD, true));
        Recommendation bagUpcycle = recommendationFor(plasticBag, "Upcycle");
        com.trash2cash.model.AnalysisResult plasticBagDto = ResultMapper.toDto(plasticBag, 1);
        check(bagUpcycle != null && bagUpcycle.getDetails().contains("small-bin liner")
                && bagUpcycle.getDetails().contains("not suitable as a pen holder")
                && plasticBagDto.getDiyUpcycleIdea().contains("not suitable as a pen holder"),
                "plastic bag advice uses flexible-item ideas");
        ItemAnalysis plasticCup = service.analyze(new WasteItem("Plastic cup", ItemCondition.GOOD, true));
        Recommendation cupUpcycle = recommendationFor(plasticCup, "Upcycle");
        check(cupUpcycle != null && cupUpcycle.getDetails().contains("pen holder"),
                "plastic cup can use a pen-holder idea");

        ItemAnalysis brokenPhone = service.analyze(new WasteItem("Old phone", ItemCondition.BROKEN, false));
        check(hasAction(brokenPhone, "Recycle") && hasAction(brokenPhone, "Dispose properly")
                && !hasAction(brokenPhone, "Sell") && !hasAction(brokenPhone, "Upcycle"),
                "broken phone: recycle + dispose, no sell, no upcycle");
        check(brokenPhone.getNote() != null, "warning when the user says non-recyclable but e-waste is recyclable");

        ItemAnalysis damagedPhone = service.analyze(new WasteItem("Old phone", ItemCondition.DAMAGED, true));
        check(hasAction(damagedPhone, "Repair"), "damaged phone: repair");

        ItemAnalysis unknown = service.analyze(new WasteItem("Mystery thing", ItemCondition.GOOD, true));
        check(!unknown.isIdentified() && unknown.getFailureMessage() != null, "unknown item gives a 'not identified' result");

        AnalysisService enhancedService = new AnalysisService(new KeywordClassifier(), allRules(), new NoImageSearch(),
                (item, material, recommendations) -> {
                    List<Recommendation> personalized = new ArrayList<>();
                    for (Recommendation recommendation : recommendations) {
                        personalized.add(new Recommendation(recommendation.getAction(),
                                "AI: " + recommendation.getReason(), "AI: " + recommendation.getDetails()));
                    }
                    return personalized;
                });
        ItemAnalysis personalizedBottle =
                enhancedService.analyze(new WasteItem("Plastic water bottle", ItemCondition.GOOD, true));
        check(personalizedBottle.getRecommendations().size() == 5
                && personalizedBottle.getRecommendations().get(0).getReason().startsWith("AI: "),
                "analysis: uses enhanced text while retaining approved actions");
    }

    private static void checkValue() {
        WasteItem noWeight = new WasteItem("Plastic bottle", ItemCondition.GOOD, true);
        WasteItem withWeight = new WasteItem("Plastic bottle", ItemCondition.GOOD, true);
        withWeight.setWeightKg(2);
        WasteItem three = new WasteItem("Plastic bottle", ItemCondition.GOOD, true);
        three.setQuantity(3);
        var plastic = MaterialFactory.create("PLASTIC");
        double one = plastic.estimateValue(noWeight.getCondition(), noWeight.getWeightKg(), noWeight.getQuantity()).getMax();
        double triple = plastic.estimateValue(three.getCondition(), three.getWeightKg(), three.getQuantity()).getMax();
        double byWeight = plastic.estimateValue(withWeight.getCondition(), withWeight.getWeightKg(), withWeight.getQuantity()).getMax();
        check(Math.abs(triple - 3 * one) < 0.0001, "value: 3 pieces = 3 times one piece");
        check(byWeight > one, "value: weight in kg is used when given");
        check(plastic.estimateValue(ItemCondition.BROKEN, 0, 1).isZero(), "value: broken item has no value");
        boolean refused = false;
        try { noWeight.setQuantity(0); } catch (IllegalArgumentException e) { refused = true; }
        check(refused, "WasteItem refuses quantity 0");
    }

    private static void checkProfit() {
        ProfitCalculator calculator = new ProfitCalculator();
        ProfitResult suggested = calculator.calculate(10, 5, 0);
        check(Math.abs(suggested.getSuggestedPrice() - 15) < 0.0001 && Math.abs(suggested.getProfit() - 25) < 0.0001,
                "profit: suggested price 15, profit 25 for cost 10 x 5");
        ProfitResult own = calculator.calculate(10, 5, 12);
        check(Math.abs(own.getProfit() - 10) < 0.0001 && !own.isUsedSuggestedPrice(), "profit: own price 12 gives profit 10");
        ProfitResult loss = calculator.calculate(10, 2, 8);
        check(loss.getProfit() < 0, "profit: a loss is shown as negative");
        boolean refused = false;
        try { calculator.calculate(-1, 1, 0); } catch (IllegalArgumentException e) { refused = true; }
        check(refused, "profit: negative cost refused");
    }

    private static void checkApiParsing() throws Exception {
        String answer = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"PLASTIC\\n\"}],\"role\":\"model\"},\"finishReason\":\"STOP\"}],\"modelVersion\":\"x\"}";
        check(GeminiClassifier.parseCategory(answer).equals("PLASTIC"), "gemini: reads the answer");
        boolean refused = false;
        try { GeminiClassifier.parseCategory("{\"text\":\"banana\"}"); } catch (ClassificationException e) { refused = true; }
        check(refused, "gemini: a strange answer is refused");
        boolean reportedFinishReason = false;
        try {
            GeminiClassifier.parseCategory("{\"candidates\":[{\"finishReason\":\"SAFETY\",\"content\":{\"parts\":[]}}]}");
        } catch (ClassificationException e) {
            reportedFinishReason = e.getMessage().contains("finish reason: SAFETY");
        }
        check(reportedFinishReason, "gemini: reports safe finish reason when no text is returned");
        boolean reportedResponseShape = false;
        try {
            GeminiClassifier.parseCategory("{\"candidates\":[]}");
        } catch (ClassificationException e) {
            reportedResponseShape = e.getMessage().contains("candidates=true")
                    && e.getMessage().contains("parts=false");
        }
        check(reportedResponseShape, "gemini: reports response shape when no text or reason is returned");

        String request = GeminiClassifier.buildRequestJson(new byte[]{1, 2, 3}, "image/png");
        check(request.contains("\"mime_type\":\"image/png\"") && request.contains("AQID") && request.contains("\"temperature\":0"),
                "gemini: the request has the photo and temperature 0");
        WasteItem promptItem = new WasteItem("Bottle \"A\"", ItemCondition.GOOD, true);
        promptItem.setPhoto(new byte[]{1, 2, 3}, "image/png");
        String classificationRequest = GeminiApiClient.buildRequestJson("Identify the photo.", promptItem);
        check(classificationRequest.contains("\"temperature\":0")
                && !classificationRequest.contains("\"maxOutputTokens\""),
                "gemini: classification keeps the default output limit");
        String recommendationRequest =
                GeminiApiClient.buildRequestJson("Advice for \"this\" item.", promptItem, 2048);
        check(recommendationRequest.contains("\"text\":\"Advice for \\\"this\\\" item.\"")
                && recommendationRequest.contains("\"mime_type\":\"image/png\"")
                && recommendationRequest.endsWith(
                        "\"}}]}],\"generationConfig\":{\"temperature\":0,\"maxOutputTokens\":2048}}"),
                "gemini: recommendation request safely includes prompt and photo");
        List<Recommendation> approved = List.of(
                new Recommendation("Recycle", "baseline reason", "baseline details"),
                new Recommendation("Reuse", "baseline reason", "baseline details"));
        List<Recommendation> enhanced = GeminiRecommendationService.parseRecommendations(
                "Recycle\tThe clean plastic item is in usable condition.\t"
                        + "1) Empty it. 2) Rinse and dry it. 3) Check local acceptance. 4) Use the proper collection point.\n"
                        + "Reuse\tIt is still usable.\t"
                        + "1) Clean it. 2) Check it for damage. 3) Use it to store small household items.",
                approved);
        check(enhanced.size() == 2 && enhanced.get(0).getAction().equals("Recycle")
                && enhanced.get(0).getDetails().contains("4) Use the proper collection point")
                && enhanced.get(1).getDetails().contains("household items"),
                "gemini: detailed advice keeps the approved actions");
        List<Recommendation> wrapped = GeminiRecommendationService.parseRecommendations(
                "Recycle\tReason for recycling.\t1) Empty and rinse the item.\n"
                        + "2) Let it dry and check local acceptance.\n\n"
                        + "Reuse\tReason for reuse.\t1) Clean the item.\n"
                        + "2) Use it to store small household items.",
                approved);
        check(wrapped.get(0).getDetails().contains("1) Empty and rinse the item. 2) Let it dry")
                && wrapped.get(1).getDetails().contains("1) Clean the item. 2) Use it"),
                "gemini: recommendation parser accepts wrapped steps");
        boolean invalidRecommendationsRefused = false;
        try {
            GeminiRecommendationService.parseRecommendations(
                    "Recycle\tRinse it.\tLet it dry.\nDonate\tGive it away.\tFind a local group.", approved);
        } catch (ClassificationException e) {
            invalidRecommendationsRefused = true;
        }
        check(invalidRecommendationsRefused, "gemini: unexpected recommendation actions are refused");
        List<Recommendation> jsonRecommendations = GeminiRecommendationService.parseRecommendations(
                "```json\n{\"recommendations\":["
                        + "{\"action\":\"Recycle\",\"details\":\"1) Empty it.\\n2) Check local acceptance.\"},"
                        + "{\"action\":\"Other\",\"reason\":\"Not approved\"}]}\n```",
                approved);
        check(jsonRecommendations.get(0).getReason().equals("baseline reason")
                && jsonRecommendations.get(0).getDetails().equals("1) Empty it. 2) Check local acceptance.")
                && jsonRecommendations.get(1).getReason().equals("baseline reason")
                && jsonRecommendations.get(1).getDetails().equals("baseline details"),
                "gemini: fenced JSON defaults optional and missing advice to approved text");
        List<Recommendation> proseWrappedJson = GeminiRecommendationService.parseRecommendations(
                "Here is the advice: {\"recommendations\":["
                        + "{\"action\":\"Reuse\",\"reason\":\"Still useful.\"}]} End.",
                approved);
        check(proseWrappedJson.get(0).getReason().equals("baseline reason")
                && proseWrappedJson.get(1).getReason().equals("Still useful.")
                && proseWrappedJson.get(1).getDetails().equals("baseline details"),
                "gemini: extracts JSON from surrounding prose");

    }

    private static void checkRecommendationFallbackLogging() throws Exception {
        String rawResponse = "RAW GEMINI RESPONSE";
        GeminiApiClient fakeGemini = new GeminiApiClient("", "") {
            @Override
            public String generateText(String prompt, WasteItem item, int maxOutputTokens) {
                return rawResponse;
            }
        };
        AnalysisService service = new AnalysisService(new KeywordClassifier(), allRules(), new NoImageSearch(),
                new GeminiRecommendationService(fakeGemini));
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;
        ItemAnalysis result;
        try {
            System.setOut(new PrintStream(capturedOutput, true, StandardCharsets.UTF_8.name()));
            result = service.analyze(new WasteItem("Plastic bottle", ItemCondition.GOOD, true));
        } finally {
            System.setOut(originalOutput);
        }
        String log = new String(capturedOutput.toByteArray(), StandardCharsets.UTF_8);
        check(result.isIdentified() && !result.getRecommendations().isEmpty()
                && log.contains("Using rule-based advice.")
                && !log.contains(rawResponse),
                "gemini: malformed recommendation fallback does not log raw response");
    }

    private static void checkMappingAndJson() {
        AnalysisService service = new AnalysisService(new KeywordClassifier(), allRules(), new NoImageSearch());
        List<com.trash2cash.model.AnalysisResult> dtos = new ArrayList<>();

        WasteItem bottle = new WasteItem("Plastic \"water\" bottle <b>", ItemCondition.GOOD, true);
        bottle.setWeightKg(1.5);
        com.trash2cash.model.AnalysisResult bottleDto = ResultMapper.toDto(service.analyze(bottle), 1);
        dtos.add(bottleDto);
        check(bottleDto.getMaterialCategory().equals("Plastic") && bottleDto.isCanUpcycle() && !bottleDto.isAnalysisFailed(),
                "mapper: plastic bottle is identified and can be upcycled");
        check("Sell".equals(bottleDto.getPrimaryAction()), "mapper: the primary action of a good plastic bottle is Sell");
        check(bottleDto.getRecommendations().size() >= 4 && bottleDto.getEstimatedMaxValue() > 0
                && bottleDto.getValueBasis().contains("1.5 kg"), "mapper: recommendations, value and its basis");

        com.trash2cash.model.AnalysisResult phoneDto =
                ResultMapper.toDto(service.analyze(new WasteItem("Old phone", ItemCondition.BROKEN, false)), 2);
        dtos.add(phoneDto);
        check(phoneDto.isShowRecyclableWarning() && phoneDto.getWarningMessage() != null && !phoneDto.isCanUpcycle()
                && phoneDto.getEstimatedMaxValue() == 0, "mapper: broken phone has a warning, no upcycling and no value");

        com.trash2cash.model.AnalysisResult failedDto =
                ResultMapper.toDto(service.analyze(new WasteItem("Mystery thing", ItemCondition.GOOD, true)), 3);
        dtos.add(failedDto);
        check(failedDto.isAnalysisFailed() && failedDto.getErrorMessage() != null, "mapper: unknown item is marked as failed");

        String json = ResultJson.toJson(dtos);
        check(json.startsWith("[{") && json.endsWith("}]") && json.contains("\"rowNumber\":3"), "json: a list with one object for each item");
        check(!json.contains("<b>") && json.contains("\\u003cb\\u003e"), "json: < and > are escaped");
        check(json.contains("\\\"water\\\""), "json: quotes inside text are escaped");
        check(!json.contains("NaN") && !json.contains("Infinity"), "json: no NaN or Infinity");
        check(ResultJson.errorJson("Item 1: bad \"x\"").equals("{\"error\":\"Item 1: bad \\\"x\\\"\"}"), "json: error answer");
        check(ResultJson.quote(null).equals("null") && ResultJson.quote("a\nb").equals("\"a\\nb\""), "json: null and line breaks");
        check(UserStore.messageFor("exists").contains("already") && UserStore.messageFor("zzz").length() > 5, "user store: error codes have sentences");
    }
}
