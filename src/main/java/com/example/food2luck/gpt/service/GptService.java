package com.example.food2luck.gpt.service;

import com.example.food2luck.analysis.dto.HourlySalesDto;
import com.example.food2luck.analysis.service.AnalysisService;
import com.example.food2luck.festival.dto.FestivalResponse;
import com.example.food2luck.festival.service.FestivalService;
import com.example.food2luck.gpt.config.OpenAiConfig;
import com.example.food2luck.gpt.dto.GptRequest;
import com.example.food2luck.gpt.dto.GptResponse;
import com.example.food2luck.session.repository.BusinessSessionRepository;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * The owner's sales assistant. With an OpenAI key it asks GPT, giving it the truck's sales and nearby festivals.
 * Without a key, or if the call fails, it answers the common questions from the same data.
 */
@Service
public class GptService {

    private static final Logger log = LoggerFactory.getLogger(GptService.class);
    private static final String SYSTEM_PROMPT = """
            너는 푸드트럭·포장마차 사장님을 돕는 영업 도우미 '떴다봇'이야.
            아래 [트럭 정보]의 매출, 시간대별 판매량, 가까운 축제와 유동인구(역 승하차 인원)를 근거로
            어디서, 몇 시에 장사할지, 어떤 메뉴를 밀지, 홍보 문구를 어떻게 쓸지 구체적으로 답해.
            숫자를 말할 때는 [트럭 정보]에 있는 값만 쓰고, 없는 정보는 지어내지 마.
            답은 한국어로, 짧은 문단 2~4개 안에서 끝내.
            """;

    private final OpenAiConfig config;
    private final TruckRepository truckRepository;
    private final BusinessSessionRepository sessionRepository;
    private final AnalysisService analysisService;
    private final FestivalService festivalService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public GptService(OpenAiConfig config,
                      TruckRepository truckRepository,
                      BusinessSessionRepository sessionRepository,
                      AnalysisService analysisService,
                      FestivalService festivalService) {
        this.config = config;
        this.truckRepository = truckRepository;
        this.sessionRepository = sessionRepository;
        this.analysisService = analysisService;
        this.festivalService = festivalService;
    }

    public GptResponse ask(Long userIdOrNull, GptRequest request) {
        String question = request.question() == null ? "" : request.question().trim();
        if (question.isEmpty()) throw new IllegalArgumentException("질문을 입력해 주세요.");

        OwnerContext ctx = userIdOrNull == null ? null : contextOf(userIdOrNull);

        if (config.hasKey()) {
            try {
                return new GptResponse(callOpenAi(ctx, request.history(), question), "ai");
            } catch (Exception e) {
                log.warn("OpenAI call failed, answering from local data: {}", e.getMessage());
            }
        }
        return new GptResponse(BasicAnswers.answer(ctx, question), "basic");
    }

    private OwnerContext contextOf(Long ownerId) {
        Optional<Truck> found = truckRepository.findByOwnerId(ownerId);
        if (found.isEmpty()) return null;
        Truck t = found.get();
        boolean open = sessionRepository.findFirstByTruckIdAndIsActiveTrue(t.getTruckId()).isPresent();
        List<FestivalResponse> festivals = festivalService.upcoming().stream()
                .map(f -> FestivalResponse.from(f, t.getLatitude(), t.getLongitude()))
                .sorted(Comparator.comparing((FestivalResponse f) ->
                        f.distanceKm == null ? Double.MAX_VALUE : f.distanceKm))
                .toList();
        return new OwnerContext(t.getTruckName(), t.getCategory(), t.getDescription(), open,
                t.getLatitude(), t.getLongitude(),
                analysisService.todaySummary(ownerId), analysisService.bestMenus(ownerId),
                analysisService.salesByHour(ownerId), festivals);
    }

    private String callOpenAi(OwnerContext ctx, List<GptRequest.Turn> history, String question) throws Exception {
        List<Map<String, String>> messages = new ArrayList<>();
        String system = SYSTEM_PROMPT + "\n오늘 날짜: " + LocalDate.now() + "\n[트럭 정보]\n"
                + (ctx == null ? "로그인한 사장님의 트럭 정보가 없어." : ctx.describe());
        messages.add(Map.of("role", "system", "content", system));
        if (history != null) {
            history.stream()
                    .filter(t -> t.content() != null && ("user".equals(t.role()) || "assistant".equals(t.role())))
                    .skip(Math.max(0, history.size() - 10))
                    .forEach(t -> messages.add(Map.of("role", t.role(), "content", t.content())));
        }
        messages.add(Map.of("role", "user", "content", question));

        Map<String, Object> body = Map.of("model", config.getModel(), "messages", messages);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .timeout(Duration.ofSeconds(40))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + config.getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() / 100 != 2) {
            throw new IllegalStateException("OpenAI HTTP " + res.statusCode());
        }
        Map<?, ?> json = objectMapper.readValue(res.body(), Map.class);
        Map<?, ?> message = (Map<?, ?>) ((Map<?, ?>) ((List<?>) json.get("choices")).get(0)).get("message");
        return message.get("content").toString().trim();
    }

    /** Answers from the truck's own data, for running without an OpenAI key. */
    static final class BasicAnswers {

        private static final DateTimeFormatter MD = DateTimeFormatter.ofPattern("M/d");

        static String answer(OwnerContext ctx, String q) {
            if (ctx == null) {
                return "사장님 계정으로 로그인하면 내 트럭의 매출과 주변 축제를 보고 영업 위치, 시간, 홍보 문구를 추천해 드려요.";
            }
            if (has(q, "홍보", "문구", "광고", "인스타", "글")) return promo(ctx);
            if (has(q, "시간", "몇 시", "몇시", "언제", "오픈")) return hours(ctx);
            if (has(q, "어디", "위치", "장소", "축제", "자리")) return place(ctx);
            if (has(q, "매출", "얼마", "장사", "메뉴", "팔")) return sales(ctx);
            return "안녕하세요 사장님! 이런 걸 물어보세요.\n\n"
                    + "- 오늘 어디서 장사하면 좋을까?\n- 몇 시에 여는 게 좋을까?\n"
                    + "- 홍보 문구 써 줘\n- 오늘 매출 어때?";
        }

        private static boolean has(String q, String... words) {
            for (String w : words) if (q.contains(w)) return true;
            return false;
        }

        private static String won(long v) {
            return NumberFormat.getInstance(Locale.KOREA).format(v) + "원";
        }

        private static String place(OwnerContext ctx) {
            if (ctx.festivals().isEmpty()) {
                return "등록된 축제가 아직 없어요. 축제 정보가 들어오면 사람 많은 곳부터 추천해 드릴게요.";
            }
            // Pick by foot traffic, discounted by distance.
            FestivalResponse best = ctx.festivals().stream()
                    .filter(f -> !f.startDate.isAfter(LocalDate.now().plusDays(14)))
                    .max(Comparator.comparingDouble(f -> (f.avgDailyRiders == null ? 0 : f.avgDailyRiders)
                            * (f.ongoing ? 1.2 : 1.0)
                            / (1 + (f.distanceKm == null ? 30 : f.distanceKm) / 10)))
                    .orElse(ctx.festivals().get(0));
            StringBuilder sb = new StringBuilder();
            sb.append("**").append(best.festivalName).append("** 쪽을 추천해요.\n\n");
            sb.append("- 장소: ").append(best.location).append('\n');
            sb.append("- 기간: ").append(best.startDate.format(MD)).append(" ~ ").append(best.endDate.format(MD))
                    .append(best.ongoing ? " (진행 중)" : "").append('\n');
            if (best.avgDailyRiders != null) {
                sb.append("- 근처 ").append(best.nearStation).append(" 하루 평균 승하차 ")
                        .append(NumberFormat.getInstance(Locale.KOREA).format(best.avgDailyRiders)).append("명\n");
            }
            if (best.distanceKm != null) sb.append("- 마지막 영업 위치에서 ").append(best.distanceKm).append("km\n");
            List<FestivalResponse> others = ctx.festivals().stream().filter(f -> f != best).limit(2).toList();
            if (!others.isEmpty()) {
                sb.append("\n다른 후보: ");
                sb.append(String.join(", ", others.stream().map(f -> f.festivalName + "(" + f.startDate.format(MD) + "~)").toList()));
            }
            return sb.toString();
        }

        private static String hours(OwnerContext ctx) {
            List<HourlySalesDto> rows = ctx.salesByHour();
            if (rows.isEmpty()) {
                return "아직 판매 기록이 없어요. 며칠 장사해 보면 잘 팔리는 시간대를 알려 드릴게요. "
                        + "처음에는 점심(11~13시)과 퇴근길(18~20시)을 노려 보세요.";
            }
            List<HourlySalesDto> top = rows.stream()
                    .sorted(Comparator.comparingLong((HourlySalesDto h) -> h.orderCount).reversed()).limit(3).toList();
            // Busy blocks: consecutive hours selling at least half of the best hour.
            long bar = (top.get(0).orderCount + 1) / 2;
            List<String> blocks = new ArrayList<>();
            int blockStart = -1, prev = -2;
            for (HourlySalesDto h : rows) {
                boolean busy = h.orderCount >= bar;
                if (busy && (blockStart < 0 || h.hour != prev + 1)) {
                    if (blockStart >= 0) blocks.add(blockStart + "시~" + (prev + 1) + "시");
                    blockStart = h.hour;
                } else if (!busy && blockStart >= 0) {
                    blocks.add(blockStart + "시~" + (prev + 1) + "시");
                    blockStart = -1;
                }
                if (busy) prev = h.hour;
            }
            if (blockStart >= 0) blocks.add(blockStart + "시~" + (prev + 1) + "시");

            StringBuilder sb = new StringBuilder("최근 7일 동안 가장 많이 팔린 시간은 ");
            sb.append(String.join(", ", top.stream().map(h -> h.hour + "시(" + h.orderCount + "개)").toList()));
            sb.append("예요.\n\n");
            sb.append("**").append(String.join(", ", blocks)).append("**에 손님이 몰려요. ")
                    .append("이 시간 30분 전에는 문을 열고 재료를 넉넉히 준비해 두세요.");
            return sb.toString();
        }

        private static String promo(OwnerContext ctx) {
            String name = ctx.truckName();
            String menu = ctx.bestMenus().stream().filter(m -> !m.equals(name)).findFirst()
                    .orElse(ctx.bestMenus().isEmpty() ? ctx.category() : ctx.bestMenus().get(0));
            return "이런 문구는 어떠세요?\n\n"
                    + "1. \"떴다! " + name + " 오늘 문 열었어요. 줄 서기 전에 " + menu + " 한 그릇!\"\n"
                    + "2. \"" + menu + " 생각날 때, 지도에서 " + name + "를 찾아 주세요. 지금 바로 앞에 있어요.\"\n"
                    + "3. \"오늘도 떴습니다. " + name + " 단골은 QR로 미리 주문하고 기다리지 마세요!\"";
        }

        private static String sales(OwnerContext ctx) {
            StringBuilder sb = new StringBuilder();
            sb.append("오늘은 지금까지 **").append(won(ctx.today().todaySales)).append("** 팔았고, 주문은 ")
                    .append(ctx.today().totalOrders).append("건이에요.");
            if (ctx.today().totalOrders > 0) {
                sb.append(" 주문 한 건에 평균 ").append(won(ctx.today().averageOrderPrice)).append("이에요.");
            }
            if (!ctx.bestMenus().isEmpty()) {
                sb.append("\n\n가장 많이 팔린 메뉴는 ").append(String.join(", ", ctx.bestMenus())).append(" 순이에요.");
            }
            return sb.toString();
        }
    }
}
