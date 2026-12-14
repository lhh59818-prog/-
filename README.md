# 아빠 출동 (Android 첫 버전)

4~7세 아이를 둔 아빠가 고민 없이 바로 놀아줄 수 있게 돕는 놀이 코치 앱입니다.
아빠가 아이와 나가 있는 동안 엄마에게는 온전한 쉬는 시간이 생겨요.

## 들어 있는 기능 (v0.2)

첫 실행 스토리 3장, 놀이 카드 찜하기 포함. 플레이스토어 소개글 초안은 [docs/store-listing.md](docs/store-listing.md).

| 탭 | 하는 일 |
|---|---|
| 🎯 오늘 놀이 | 아빠 칭호(초보 아빠 → 동네 전설), 아빠 체력(방전/보통/쌩쌩) · 시간(10분/30분/1시간) · 장소(집/밖) 3번 누르면 놀이 1개 추천. 이번 주 미션 3개와 배지 |
| 🃏 놀이 카드 | 놀이 카드 89장. 준비물 0~1개, 3단계 설명, 첫마디 대본, 아빠도 재밌는 포인트 |
| 🚀 출동 플랜 | 2~3시간 코스 자동 생성: 무료 장소 + 놀이 2개 + 간식 + 귀가 (엄마 자유시간 확보), 엄마의 출동 요청 보내기 |
| 📒 놀이 일지 | 사진 1장 + 한 줄 기록 + 아이 반응. 누적 통계, "엄마에게 보내기", 월간 아빠 리포트 이미지 공유 |
| ⚙️ 설정 | 개인정보처리방침, 모든 기록 지우기 |

회원가입·서버·위치·광고가 없습니다. 모든 기록은 휴대폰 안에만 저장돼요.

## 앱 파일 받는 법

코드가 `main`에 올라가면 GitHub가 자동으로 앱을 만들어요.

1. 저장소 위쪽 **Actions** 탭 → 맨 위 초록 체크(✅) 실행 클릭
2. 아래 **Artifacts**에서
   - `test-apk`: 내 휴대폰에 바로 설치해 보는 파일 (압축 풀고 .apk 설치)
   - `playstore-aab`: 플레이스토어에 올리는 파일 (서명 키를 등록한 뒤부터 생겨요)

## 플레이스토어 출시 순서

1. **Google Play Console 가입** (https://play.google.com/console) · 등록비 25달러 1회 · 본인 인증
2. **서명 키 등록**: 저장소 Settings → Secrets and variables → Actions에 아래 4개를 넣어요
   `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
   (키 파일 원본은 꼭 따로 안전하게 보관하세요. 이 저장소에는 절대 올리지 않아요.)
3. **개인정보처리방침 주소**: 저장소 Settings → Pages → Branch `main`, 폴더 `/docs` 저장
   → `https://lhh59818-prog.github.io/-/privacy-policy.html`
4. **앱 만들기**: Play Console에서 앱 생성 → 앱 콘텐츠(개인정보처리방침, 광고 없음, 대상 연령 "만 18세 이상", 데이터 보안 "수집 안 함") 작성
5. **비공개 테스트**: `playstore-aab`를 올리고 테스터 **12명 이상이 14일 연속** 참여
   (2023년 11월 이후 만든 개인 계정의 필수 조건)
6. **프로덕션 액세스 신청** → 심사 통과 후 출시

## 개발 메모

- Kotlin + Jetpack Compose, minSdk 26, targetSdk 36
- 놀이 내용: `app/src/main/java/kr/appachuldong/app/data/Plays.kt`
- 무료 장소·출동 플랜: `data/Plan.kt`
- 일지 저장: `data/Journal.kt` (SharedPreferences + 앱 내부 사진 폴더)
