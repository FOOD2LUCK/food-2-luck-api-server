# 떴냐? 떴다! API 서버

Spring Boot 4 (Java 17) API 서버예요.

## 실행

```bash
./gradlew bootRun      # http://localhost:8080, API 문서는 /swagger-ui.html
```

아무 설정 없이 실행하면 H2 파일 DB(`./data`)를 쓰고, 단국대 죽전캠퍼스 주변의 **예시 데이터**
(트럭 7곳, 메뉴, 일주일 치 주문, 리뷰, 축제)를 넣어요. 예시 데이터의 가게, 축제, 승하차 인원은 모두 지어낸 값이에요.

## 환경 변수

| 이름 | 설명 |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | MySQL 등 다른 DB (예: `jdbc:mysql://localhost:3306/food2luck`) |
| `JWT_SECRET` | 토큰 서명 키 (32자 이상, 운영에서는 꼭 바꾸기) |
| `OPENAI_API_KEY`, `OPENAI_MODEL` | AI 영업 도우미. 없으면 트럭 데이터로 직접 답해요 |
| `SPRING_PROFILES_ACTIVE=google,kakao` + `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `KAKAO_CLIENT_ID`, `KAKAO_CLIENT_SECRET` | 소셜 로그인 |
| `FRONTEND_URL`, `CORS_ORIGINS` | 로그인 후 돌아갈 프론트 주소, 허용할 출처 |
| `DEMO_ENABLED` | `false`면 데모 로그인과 예시 데이터를 끄기 |
| `UPLOAD_DIR` | 업로드한 이미지 저장 위치 (기본 `./uploads`) |

## 주요 API

| 기능 | API |
| --- | --- |
| 로그인 | `GET /auth/providers`, `POST /auth/demo/login`, `POST /auth/refresh`, `/oauth2/authorization/{google,kakao}` |
| 회원가입 | `POST /owners/profile`, `POST /customers/profile`, `GET /users` |
| 영업 | `POST /business/start`, `POST /business/end`, `GET /business/current` |
| 트럭 | `GET /trucks/nearby`, `GET /trucks/{id}`, `GET /trucks/me`, `PATCH /trucks` |
| 메뉴 | `POST /menus`, `PATCH /menus/{id}`, `DELETE /menus/{id}` |
| 주문 | `POST /orders/cart`, `GET /orders/{id}`, `GET /orders`, `PATCH /orders/{id}` |
| 리뷰, 즐겨찾기 | `POST /reviews`, `GET /{truckId}/reviews/summary`, `/favorites` |
| 분석 | `GET /analysis/today-summary`, `/sales-by-hour`, `/best-menus` |
| 축제, AI | `GET /festivals`, `POST /gpt/ask` |
| 이미지 | `POST /uploads` |
