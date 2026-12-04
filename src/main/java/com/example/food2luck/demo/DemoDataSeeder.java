package com.example.food2luck.demo;

import com.example.food2luck.auth.controller.AuthController;
import com.example.food2luck.auth.entity.Auth;
import com.example.food2luck.auth.entity.Provider;
import com.example.food2luck.auth.repository.AuthRepository;
import com.example.food2luck.customer.entity.CustomerProfile;
import com.example.food2luck.customer.entity.CustomerProfile.NotificationRadius;
import com.example.food2luck.customer.repository.CustomerProfileRepository;
import com.example.food2luck.favorite.entity.Favorite;
import com.example.food2luck.favorite.repository.FavoriteRepository;
import com.example.food2luck.festival.entity.Festival;
import com.example.food2luck.festival.repository.FestivalRepository;
import com.example.food2luck.inventory.entity.Inventory;
import com.example.food2luck.inventory.repository.InventoryRepository;
import com.example.food2luck.menu.entity.Menu;
import com.example.food2luck.menu.repository.MenuRepository;
import com.example.food2luck.order.entity.Order;
import com.example.food2luck.order.repository.OrderRepository;
import com.example.food2luck.owner.entity.OwnerProfile;
import com.example.food2luck.owner.entity.OwnerProfile.Category;
import com.example.food2luck.owner.repository.OwnerProfileRepository;
import com.example.food2luck.review.entity.Review;
import com.example.food2luck.review.repository.ReviewRepository;
import com.example.food2luck.session.entity.BusinessSession;
import com.example.food2luck.session.repository.BusinessSessionRepository;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import com.example.food2luck.user.entity.User;
import com.example.food2luck.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fills an empty database with sample trucks, menus, orders, reviews and festivals
 * around Dankook University's Jukjeon campus, so the app can be tried without real data.
 * Runs only when app.demo.enabled is true and there are no trucks yet.
 * Every name, number and festival here is made up.
 */
@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String IMG = "https://images.unsplash.com/photo-%s?w=640&h=640&fit=crop&q=70";

    private final boolean enabled;
    private final UserRepository users;
    private final AuthRepository auths;
    private final OwnerProfileRepository owners;
    private final CustomerProfileRepository customers;
    private final TruckRepository trucks;
    private final MenuRepository menus;
    private final InventoryRepository inventories;
    private final BusinessSessionRepository sessions;
    private final OrderRepository orders;
    private final ReviewRepository reviews;
    private final FavoriteRepository favorites;
    private final FestivalRepository festivals;
    private final Random random = new Random(42);

    public DemoDataSeeder(@Value("${app.demo.enabled}") boolean enabled,
                          UserRepository users, AuthRepository auths,
                          OwnerProfileRepository owners, CustomerProfileRepository customers,
                          TruckRepository trucks, MenuRepository menus, InventoryRepository inventories,
                          BusinessSessionRepository sessions, OrderRepository orders,
                          ReviewRepository reviews, FavoriteRepository favorites,
                          FestivalRepository festivals) {
        this.enabled = enabled;
        this.users = users;
        this.auths = auths;
        this.owners = owners;
        this.customers = customers;
        this.trucks = trucks;
        this.menus = menus;
        this.inventories = inventories;
        this.sessions = sessions;
        this.orders = orders;
        this.reviews = reviews;
        this.favorites = favorites;
        this.festivals = festivals;
    }

    private static String img(String id) {
        return IMG.formatted(id);
    }

    private record MenuSeed(String name, int price, String description, String image) {}

    private record TruckSeed(String name, Category category, String description, String image,
                             double lat, double lng, boolean open, List<MenuSeed> menus) {}

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled || trucks.count() > 0) return;
        log.info("Seeding demo data");

        // Customers (review authors). The first one is the demo customer account.
        String[] nicknames = {"떴냐단골", "죽전먹보", "단국새내기", "야식요정", "떡순이", "퇴근길직장인", "분식러버", "수지주민"};
        List<Long> customerIds = new ArrayList<>();
        for (String nick : nicknames) {
            User u = users.save(new User(User.Role.CUSTOMER));
            customers.save(new CustomerProfile(u.getUserId(), nick, null, null, null, true, true, NotificationRadius.KM_3));
            customerIds.add(u.getUserId());
        }
        auths.save(new Auth(customerIds.get(0), Provider.DEMO, AuthController.DEMO_CUSTOMER, null));

        String tteok = "1635363638580-c2809d049eee";
        List<TruckSeed> seeds = List.of(
                new TruckSeed("상남자 떡볶이", Category.BUNSIK,
                        "매운 떡볶이와 바삭한 튀김을 파는 분식 트럭이에요. 단국대 정문 앞에 자주 떠요.",
                        img(tteok), 37.32205, 127.12610, true, List.of(
                        new MenuSeed("상남자 떡볶이", 6000, "쌀떡에 매콤달콤한 고추장 양념", img(tteok)),
                        new MenuSeed("치즈 떡볶이", 7500, "모짜렐라 치즈를 듬뿍 올린 떡볶이", img(tteok)),
                        new MenuSeed("모둠 튀김", 5000, "김말이, 고구마, 오징어 튀김 5개", img("1562967914-608f82629710")),
                        new MenuSeed("고기 만두", 4500, "찜기에 쪄 낸 고기 만두 6개", img("1563245372-f21724e3856d")))),
                new TruckSeed("불맛 닭꼬치", Category.MEAT,
                        "숯불에 직접 구운 닭꼬치. 소금, 데리야끼, 매운맛 세 가지예요.",
                        img("1555939594-58d7cb561ad1"), 37.32460, 127.10880, true, List.of(
                        new MenuSeed("소금 닭꼬치", 4000, null, img("1555939594-58d7cb561ad1")),
                        new MenuSeed("데리야끼 닭꼬치", 4500, null, img("1555939594-58d7cb561ad1")),
                        new MenuSeed("불닭 꼬치", 4500, null, img("1555939594-58d7cb561ad1")))),
                new TruckSeed("달리는 스테이크", Category.MEAT,
                        "한 끼 든든한 스테이크 덮밥과 감자튀김",
                        img("1529692236671-f1f6cf9683ba"), 37.31840, 127.12010, true, List.of(
                        new MenuSeed("스테이크 덮밥", 12000, null, img("1529692236671-f1f6cf9683ba")),
                        new MenuSeed("스테이크 & 감자튀김", 14000, null, img("1600891964092-4316c288032e")))),
                new TruckSeed("바삭 치킨텐더", Category.FRIED,
                        "주문 즉시 튀기는 치킨텐더", img("1562967914-608f82629710"),
                        37.32710, 127.11690, false, List.of(
                        new MenuSeed("치킨텐더 5조각", 6500, null, img("1562967914-608f82629710")),
                        new MenuSeed("치킨텐더 10조각", 12000, null, img("1562967914-608f82629710")))),
                new TruckSeed("죽전 수제버거", Category.MEAT,
                        "두툼한 패티를 바로 구워 주는 수제버거", img("1568901346375-23c9450c58cd"),
                        37.31560, 127.10950, true, List.of(
                        new MenuSeed("클래식 치즈버거", 8500, null, img("1568901346375-23c9450c58cd")),
                        new MenuSeed("더블 패티 버거", 11000, null, img("1568901346375-23c9450c58cd")))),
                new TruckSeed("동글 미니빵", Category.CAFE,
                        "갓 구운 미니빵과 따뜻한 음료", img("1606491956689-2ea866880c84"),
                        37.32950, 127.12730, false, List.of(
                        new MenuSeed("미니빵 10알", 4000, null, img("1606491956689-2ea866880c84")),
                        new MenuSeed("미니빵 20알", 7000, null, img("1606491956689-2ea866880c84")))),
                new TruckSeed("웍 볶음면", Category.BUNSIK,
                        "센 불에 바로 볶는 볶음면", img("1626804475297-41608ea09aeb"),
                        37.31990, 127.13350, false, List.of(
                        new MenuSeed("매콤 볶음면", 8000, null, img("1626804475297-41608ea09aeb")),
                        new MenuSeed("간장 볶음면", 7500, null, img("1585032226651-759b368d7246"))))
        );

        Truck demoTruck = null;
        List<Long> demoMenuIds = new ArrayList<>();
        int[] menuPopularity = {6, 3, 4, 2};

        for (int i = 0; i < seeds.size(); i++) {
            TruckSeed s = seeds.get(i);
            User owner = users.save(new User(User.Role.OWNER));
            String ownerName = i == 0 ? "홍길동" : "사장님" + (i + 1);
            owners.save(new OwnerProfile(owner.getUserId(), s.name(), ownerName,
                    "000-00-0000" + i, null, s.category(), true));
            Truck truck = new Truck(owner.getUserId(), s.name(), s.description(), s.image(), s.category().getLabel());
            truck.moveTo(s.lat(), s.lng());
            truck = trucks.save(truck);

            for (MenuSeed m : s.menus()) {
                Menu menu = menus.save(new Menu(truck.getTruckId(), m.name(), m.price(), m.description(),
                        m.image(), true, LocalDateTime.now().minusDays(30)));
                inventories.save(new Inventory(menu.menuId, 40 + random.nextInt(40), true, LocalDateTime.now()));
                if (i == 0) demoMenuIds.add(menu.menuId);
            }
            if (s.open()) {
                sessions.save(new BusinessSession(truck.getTruckId(),
                        LocalDateTime.now().minusMinutes(30 + random.nextInt(90)), null, s.lat(), s.lng(), true));
            }
            if (i == 0) {
                demoTruck = truck;
                auths.save(new Auth(owner.getUserId(), Provider.DEMO, AuthController.DEMO_OWNER, null));
            }
            seedReviews(truck.getTruckId(), customerIds, i == 0 ? 14 : 2 + random.nextInt(5));
        }

        seedOrders(demoTruck, demoMenuIds, menuPopularity, customerIds);

        favorites.save(new Favorite(customerIds.get(0), demoTruck.getTruckId(), LocalDateTime.now().minusDays(3)));
        favorites.save(new Favorite(customerIds.get(0), demoTruck.getTruckId() + 2, LocalDateTime.now().minusDays(2)));
        favorites.save(new Favorite(customerIds.get(0), demoTruck.getTruckId() + 5, LocalDateTime.now().minusDays(1)));

        seedFestivals();
    }

    private void seedReviews(Long truckId, List<Long> customerIds, int count) {
        String[][] texts = {
                {"5", "떡볶이 진짜 맛있어요. 사장님도 친절하시고 또 올게요!"},
                {"5", "QR로 미리 주문해서 기다리지 않고 바로 받았어요."},
                {"4", "양 많고 맛있어요. 조금만 덜 맵게도 해 주시면 좋겠어요."},
                {"5", "수업 끝나고 지나가다 떴다 알림 보고 왔어요 ㅎㅎ"},
                {"4", "튀김이 바삭바삭해요."},
                {"5", "웨이팅해도 먹을 가치 있음"},
                {"3", "맛있는데 오늘은 조금 오래 기다렸어요."},
                {"5", "치즈 떡볶이 강추합니다"},
        };
        for (int i = 0; i < count; i++) {
            String[] t = texts[(i + truckId.intValue()) % texts.length];
            reviews.save(new Review(truckId, customerIds.get(i % customerIds.size()), Integer.parseInt(t[0]), t[1],
                    null, LocalDateTime.now().minusDays(i).minusHours(random.nextInt(8))));
        }
    }

    /**
     * Seven days of closed sessions with orders spread over the day (lunch and evening peaks),
     * plus today's open session with a few orders still waiting.
     */
    private void seedOrders(Truck truck, List<Long> menuIds, int[] popularity, List<Long> customerIds) {
        int[] hourWeight = new int[24];
        int[][] curve = {{11, 4}, {12, 9}, {13, 7}, {14, 3}, {15, 2}, {16, 3}, {17, 6}, {18, 10}, {19, 9}, {20, 6}, {21, 4}, {22, 2}};
        for (int[] c : curve) hourWeight[c[0]] = c[1];

        LocalDate today = LocalDate.now();
        for (int day = 6; day >= 1; day--) {
            LocalDate date = today.minusDays(day);
            BusinessSession s = sessions.save(new BusinessSession(truck.getTruckId(),
                    date.atTime(10, 50), date.atTime(22, 40), truck.getLatitude(), truck.getLongitude(), false));
            int number = 0;
            for (int[] c : curve) {
                int tickets = c[1] + random.nextInt(3);
                for (int k = 0; k < tickets; k++) {
                    LocalDateTime at = date.atTime(c[0], random.nextInt(60));
                    addTicket(s.sessionId, ++number, at, menuIds, popularity, customerIds, Order.Status.DONE);
                }
            }
        }

        // Today: the open session started earlier; orders up to now, the latest few still waiting.
        BusinessSession open = sessions.findFirstByTruckIdAndIsActiveTrue(truck.getTruckId()).orElseThrow();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusHours(5);
        open.startTime = start.minusMinutes(10);
        sessions.save(open);
        int number = 0;
        for (LocalDateTime at = start; at.isBefore(now.minusMinutes(12)); at = at.plusMinutes(6 + random.nextInt(8))) {
            int w = hourWeight[at.getHour()];
            if (random.nextInt(10) >= Math.max(w, 3)) continue;
            addTicket(open.sessionId, ++number, at, menuIds, popularity, customerIds, Order.Status.DONE);
        }
        Order.Status[] waiting = {Order.Status.COOKING, Order.Status.ORDERED, Order.Status.ORDERED};
        for (int k = 0; k < waiting.length; k++) {
            addTicket(open.sessionId, ++number, now.minusMinutes(9 - k * 3L), menuIds, popularity, customerIds, waiting[k]);
        }
    }

    private void addTicket(Long sessionId, int number, LocalDateTime at, List<Long> menuIds, int[] popularity,
                           List<Long> customerIds, Order.Status status) {
        int lines = 1 + (random.nextInt(10) < 3 ? 1 : 0);
        List<Long> used = new ArrayList<>();
        boolean guest = random.nextInt(10) < 4;
        Long userId = guest ? null : customerIds.get(random.nextInt(customerIds.size()));
        for (int l = 0; l < lines; l++) {
            Long menuId = pick(menuIds, popularity);
            if (used.contains(menuId)) continue;
            used.add(menuId);
            Order o = new Order(sessionId, menuId, userId, status, number, guest, 1 + (random.nextInt(10) < 2 ? 1 : 0));
            o.backdate(at);
            orders.save(o);
        }
    }

    private Long pick(List<Long> ids, int[] weights) {
        int total = 0;
        for (int w : weights) total += w;
        int r = random.nextInt(total);
        for (int i = 0; i < ids.size(); i++) {
            r -= weights[i];
            if (r < 0) return ids.get(i);
        }
        return ids.get(0);
    }

    /** Sample festivals near Jukjeon. Names and rider counts are made up; dates move with today. */
    private void seedFestivals() {
        LocalDate t = LocalDate.now();
        festivals.save(new Festival("죽전 카페거리 겨울 야시장", "용인시 수지구 죽전동 카페거리",
                t.minusDays(2), t.plusDays(12), "용인시 수지구", "죽전역", 41200, 37.32620, 127.10560));
        festivals.save(new Festival("탄천 별빛 산책 축제", "성남시 분당구 정자동 탄천 산책로",
                t.plusDays(3), t.plusDays(10), "성남시", "정자역", 52800, 37.36660, 127.10820));
        festivals.save(new Festival("수지 문화공원 크리스마스 마켓", "용인시 수지구 풍덕천동 수지체육공원",
                t.plusDays(6), t.plusDays(20), "용인문화재단", "수지구청역", 23500, 37.32260, 127.09530));
        festivals.save(new Festival("광교 호수 불빛 축제", "수원시 영통구 광교호수공원",
                t.minusDays(5), t.plusDays(25), "수원시", "광교중앙역", 31700, 37.28400, 127.06540));
        festivals.save(new Festival("보정동 카페거리 플리마켓", "용인시 기흥구 보정동 카페거리",
                t.plusDays(1), t.plusDays(2), "보정동 상인회", "보정역", 18900, 37.31240, 127.10940));
        festivals.save(new Festival("동탄 센트럴파크 겨울 축제", "화성시 동탄 센트럴파크",
                t.plusDays(9), t.plusDays(31), "화성시", "동탄역", 38600, 37.20050, 127.07390));
    }
}
