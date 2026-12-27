# 개인정보 처리방침 — BoxMetric (`com.northfield.boxmetric`)

**시행일:** 2026년 12월 27일  
**발행자:** Northfield Software LTD (Maani Singh)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**지원 및 개인정보 문의:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**호스팅된 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. 로컬 우선 측정 및 강제 계정 없음
BoxMetric의 핵심 광학 보정, 평면 호모그래피 계산, 부피 중량 계산, 3D 절단 시뮬레이터, CSV/JSON 내보내기는 계정 생성이나 카메라 프레임 업로드 없이 **기기 내에서 100% 로컬로 작동**합니다.

## 2. 카메라 및 사진 접근 권한
- **카메라 권한 (`android.permission.CAMERA`):** CameraX를 통한 라이브 소포 보정 뷰파인더 렌더링 및 기기 내 프레임 일시 정지에만 독점적으로 사용됩니다.
- 카메라 프레임은 원격으로 기록, 저장되거나 제3자 광고주와 공유되지 않습니다.

## 3. 선택적 Pro 기능 (AI 패킹 및 클라우드 동기화)
BoxMetric Pro로 업그레이드하고 클라우드 기능을 명시적으로 활성화하는 경우:
- **Google 로그인 및 Firebase Auth:** 설정에서 **Google로 로그인**을 탭할 때만 계정(`uid`)에 국한된 인증이 수행됩니다.
- **클라우드 Firestore 동기화:** 저장된 소포 치수, SKU 상자 프리셋, 사용자 정의 운송사 제수 프로파일만 비공개 경로 `/users/{uid}/` 아래에 동기화됩니다.
- **Gemini 2.5 Flash AI 패커:** 테이블 위의 아이템을 분석할 때 선택한 아이템 설명과 옵션 사진이 Firebase AI Logic으로 전송되어 최적의 상자 권장 사항을 반환합니다.

## 4. 광고 및 트래커 없음
BoxMetric에는 광고 SDK나 행동 분석 도구가 포함되어 있지 않으며 개인 데이터를 판매하지 않습니다.

## 5. 데이터 삭제 및 연락처
로그북에서 언제든지 로컬 측정값을 삭제하거나, 설정에서 클라우드 동기화를 로그아웃하거나, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 데이터 삭제를 요청할 수 있습니다.
